package com.zzy.consultant.service;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.time.Duration;
import java.util.List;

public interface RedisChatMemoryService extends ChatMemoryStore {
    
    /**
     * 检查指定memoryId是否存在消息
     */
    boolean hasMessages(Object memoryId);
    
    /**
     * 获取消息数量
     */
    int getMessageCount(Object memoryId);
    
    /**
     * 设置消息过期时间
     */
    void setExpiration(Object memoryId, Duration duration);
    
    /**
     * 清空所有聊天记录（谨慎使用）
     */
    void clearAllMessages();
    
    /**
     * 批量删除消息
     */
    void deleteMessagesByPattern(String pattern);
    
    /**
     * 获取所有活跃的memoryId
     */
    List<String> getAllActiveMemoryIds();
}