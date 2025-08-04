package com.zzy.consultant.listener;

import com.alibaba.fastjson2.JSON;
import com.zzy.consultant.entity.pojo.TalkMessage;
import com.zzy.consultant.mapper.TalkMessageMapper;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TalkListener {
    @Autowired
    private TalkMessageMapper talkMessageMapper;

    @RabbitListener(bindings = @QueueBinding(
            value=@Queue("talk.queue"),
            exchange=@Exchange(value = "talk.exchange",type = "direct"),
            key = "talk.key"
    ))
    public void saveTalk(String  messageJson) {
        //序列化成对象
        TalkMessage talkMessage = JSON.parseObject(messageJson, TalkMessage.class);
        //数据库存储 用户聊天记录
        talkMessageMapper.insert(talkMessage);

    }

}
