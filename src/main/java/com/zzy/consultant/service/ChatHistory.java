package com.zzy.consultant.service;

import com.zzy.consultant.entity.vo.TalkHistoryResponse;
import com.zzy.consultant.entity.vo.TalkSessionResponse;
import jakarta.servlet.http.HttpServletRequest;
import reactor.core.publisher.Flux;

import java.util.List;

public interface ChatHistory {
    List<TalkSessionResponse> getHistory(Long userId);

    List<TalkHistoryResponse> getHistoryByMemoryAndUserId(String memoryId, String userId);

}
