package com.zzy.consultant.service.impl;

import com.zzy.consultant.entity.pojo.TalkMessage;
import com.zzy.consultant.entity.vo.TalkHistoryResponse;
import com.zzy.consultant.entity.vo.TalkSessionResponse;
import com.zzy.consultant.mapper.TalkMessageMapper;
import com.zzy.consultant.service.ChatHistory;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatHistoryImpl  implements ChatHistory {
    @Autowired
    private TalkMessageMapper talkMessageMapper;
    @Override
    public List<TalkSessionResponse> getHistory(Long userId) {
        // 根据userId获取会话列表，获取最早的会话记录
        List<TalkMessage> earliestMessages = talkMessageMapper.getEarliestMessagesByUserId(userId);

        return earliestMessages.stream()
                .map(message -> new TalkSessionResponse(
                    String.valueOf(message.getMessageId()), // memoryId
                    message.getText() // 最早的消息内容
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<TalkHistoryResponse> getHistoryByMemoryAndUserId(String memoryId, String userId) {
        return talkMessageMapper.getHistoryByMemoryAndUserId(memoryId, userId);
    }
}
