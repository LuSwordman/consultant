package com.zzy.consultant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zzy.consultant.entity.pojo.TalkMessage;
import com.zzy.consultant.entity.vo.TalkHistoryResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TalkMessageMapper extends BaseMapper<TalkMessage> {
    /**
     * 根据memoryId分组排序取最早消息
     * @param userId
     * @return
     */
    @Select("SELECT t.* FROM talk_message t " +
        "JOIN (SELECT MIN(id) AS min_id FROM talk_message " +
        "WHERE user_id = #{userId} GROUP BY message_id) AS sub " +
        "ON t.id = sub.min_id ORDER BY t.created_at ASC")
    List<TalkMessage> getEarliestMessagesByUserId(@Param("userId") Long userId);

    /**
     * 根据memoryId和userId获取对话历史
     * @param memoryId
     * @param userId
     * @return
     */
    @Select("SELECT * FROM talk_message WHERE message_id = #{memoryId}" +
            "  AND user_id = #{userId}" +
            "ORDER BY created_at ASC;")
    List<TalkHistoryResponse> getHistoryByMemoryAndUserId(String memoryId, String userId);
}
