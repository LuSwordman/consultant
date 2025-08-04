package com.zzy.consultant.aiservices;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;


//自动创建代理对象 为改接口创建代理对象
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT, //手动装配
        chatModel = "openAiChatModel", //非流式输出
        streamingChatModel = "openAiStreamingChatModel", //流式输出
        chatMemoryProvider = "chatMemoryProvider", //配置会话记忆提供者对象
        contentRetriever = "contentRetriever"//配置内容检索器对象
)
public interface ConsultantService {

    // 用于聊天的方法 阻塞式
    // 本项目用时间戳作为memoryId
    @SystemMessage(fromResource = "system.txt")
    Flux<String> chat(@MemoryId String memoryId, @UserMessage String message);

}
