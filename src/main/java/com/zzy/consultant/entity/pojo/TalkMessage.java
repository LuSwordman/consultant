package com.zzy.consultant.entity.pojo;

import lombok.Data;

@Data
public class TalkMessage {
    private Long id;
    //会话Id
    private Long messageId;
    private Long userId;

    private String type;  // [SYSTEM], USER, AI
    private String text;
    // 构造器、getter/setter
    public TalkMessage(Long messageId, Long userId, String type, String text) {
        this.messageId = messageId;
        this.userId = userId;
        this.type = type;
        this.text = text;
    }
}
