package com.zzy.consultant.controller;

import com.zzy.consultant.aiservices.ConsultantService;
import com.zzy.consultant.entity.vo.TalkHistoryResponse;
import com.zzy.consultant.entity.vo.TalkSessionResponse;
import com.zzy.consultant.service.ChatHistory;
import com.zzy.consultant.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
public class ChatController {

    @Autowired
    private ConsultantService consultantService;

    @Autowired
    private ChatHistory chatHistory;

    /**
     * 聊天入口
     * @param memoryId
     * @param message
     * @return
     */
    @GetMapping(value = "/chat",produces = "text/html;charset=UTF-8")
    public Flux<String> chat(String memoryId, String userId, String message, @RequestHeader(name = "Authorization", required = false) String authorizationHeader) {

        String memoryAndUserId = memoryId + ":" + userId;
        return consultantService.chat(memoryAndUserId, message);
    }

    /**
     * 获取历史会话
     */
    @GetMapping("chat/history")
    public List<TalkSessionResponse> getHistory(@RequestParam Long userId) {
        return chatHistory.getHistory(userId);

    }
    /**
     * 根据memory和用户id获取聊天记录
     */
    @GetMapping("chat/getHistoryByMemoryAndUserId")
    public List<TalkHistoryResponse> getHistoryByMemoryAndUserId(@RequestParam String memoryId, @RequestParam String userId) {
        return chatHistory.getHistoryByMemoryAndUserId(memoryId, userId);
    }
}
