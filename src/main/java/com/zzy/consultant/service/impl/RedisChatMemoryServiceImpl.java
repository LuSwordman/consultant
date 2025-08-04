package com.zzy.consultant.service.impl;

import com.alibaba.fastjson2.JSON;
import com.zzy.consultant.entity.pojo.TalkMessage;
import com.zzy.consultant.service.RedisChatMemoryService;
import dev.langchain4j.data.message.*;
import dev.langchain4j.memory.ChatMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RedisChatMemoryServiceImpl implements RedisChatMemoryService {

    private static final String CHAT_MEMORY_PREFIX = "chat:memory:";
    
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        log.info("开始获取消息，memoryId: {}", memoryId);
        String key = buildKey(memoryId);
        String json = redisTemplate.opsForValue().get(key);
        
        if (json == null || json.isEmpty()) {
            log.info("没有找到记忆消息，返回空列表，memoryId: {}", memoryId);
            return List.of();
        }
        
        try {
            List<ChatMessage> messages = ChatMessageDeserializer.messagesFromJson(json);
            log.info("成功获取消息列表，数量: {}, memoryId: {}", messages.size(), memoryId);
            return messages;
        } catch (Exception e) {
            log.error("反序列化消息失败，memoryId: {}", memoryId, e);
            return List.of();
        }
    }
    
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        // todo 后续持久化到数据库中
        log.info("开始更新消息，memoryId: {}, 消息数量: {}", memoryId, messages.size());
        String key = buildKey(memoryId);
        
        try {
            String json = ChatMessageSerializer.messagesToJson(messages);
            redisTemplate.opsForValue().set(key, json, Duration.ofDays(1));
            log.info("消息已更新到Redis，memoryId: {}", memoryId);

             // 2. 同步持久化到数据库
            persistMessagesToDb((String) memoryId, messages);
            log.info("消息已持久化到数据库，memoryId: {}", memoryId);
        } catch (Exception e) {
            log.error("序列化或存储消息失败，memoryId: {}", memoryId, e);
            throw new RuntimeException("更新消息失败", e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        log.info("删除消息，memoryId: {}", memoryId);
        String key = buildKey(memoryId);
        Boolean deleted = redisTemplate.delete(key);
        log.info("删除结果: {}, memoryId: {}", deleted, memoryId);
    }
    
    @Override
    public boolean hasMessages(Object memoryId) {
        String key = buildKey(memoryId);
        Boolean exists = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(exists);
    }
    
    @Override
    public int getMessageCount(Object memoryId) {
        List<ChatMessage> messages = getMessages(memoryId);
        return messages != null ? messages.size() : 0;
    }
    
    @Override
    public void setExpiration(Object memoryId, Duration duration) {
        String key = buildKey(memoryId);
        redisTemplate.expire(key, duration);
        log.info("设置过期时间: {}, memoryId: {}", duration, memoryId);
    }
    
    @Override
    public void clearAllMessages() {
        log.warn("警告：正在清空所有聊天记录");
        String pattern = CHAT_MEMORY_PREFIX + "*";
        deleteMessagesByPattern(pattern);
    }
    
    @Override
    public void deleteMessagesByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            Long deletedCount = redisTemplate.delete(keys);
            log.info("批量删除消息完成，删除数量: {}, 模式: {}", deletedCount, pattern);
        } else {
            log.info("没有找到匹配的key，模式: {}", pattern);
        }
    }
    
    @Override
    public List<String> getAllActiveMemoryIds() {
        String pattern = CHAT_MEMORY_PREFIX + "*";
        Set<String> keys = redisTemplate.keys(pattern);
        
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }
        
        return keys.stream()
                .map(key -> key.substring(CHAT_MEMORY_PREFIX.length()))
                .collect(Collectors.toList());
    }
    
    /**
     * 构建Redis key
     */
    private String buildKey(Object memoryId) {
        return CHAT_MEMORY_PREFIX + memoryId.toString();
    }


     // 2. 同步持久化到数据库
     private void persistMessagesToDb(String memoryAndUserId, List<ChatMessage> messages){
        //总是发送最后一次ai与用户的对话
         if (messages.size()%2 == 1 && messages.size() > 2){
             UserMessage lastUserMessage = (UserMessage) messages.get(messages.size() - 2);
             AiMessage lastAiMessage = (AiMessage) messages.get(messages.size()-1);

             String userAndInformationMessageStr = lastUserMessage.singleText();
             String aiMessageStr = lastAiMessage.text();
             //处理rag
             String[] split = userAndInformationMessageStr.split("\n\nAnswer using the following information:");
             String userMessageStr = split[0];
//
//             System.err.println("用户消息：" + userMessageStr);
//             System.err.println("AI消息：" + aiMessageStr);

             String[] split1 = memoryAndUserId.split(":");
             String memoryId = split1[0];
             String userId = split1[1];
             System.err.println("memoryId:" + memoryId);
             System.err.println("userId:" + userId);
             //用户聊天记录
             TalkMessage talkMessage = new TalkMessage(Long.valueOf(memoryId), Long.valueOf(userId), "USER", userMessageStr);
             //AI聊天记录
             TalkMessage talkMessage1 = new TalkMessage(Long.valueOf(memoryId), Long.valueOf(userId), "AI", aiMessageStr);
             //序列化
             String json1 = JSON.toJSONString(talkMessage);
             String json2 = JSON.toJSONString(talkMessage1);
             System.err.println("发送的json1：" + json1);
             System.err.println("发送的json2：" + json2);
             //发送mq
             rabbitTemplate.convertAndSend("talk.exchange", "talk.key", json1);
             rabbitTemplate.convertAndSend("talk.exchange", "talk.key", json2);

         }
     }


}