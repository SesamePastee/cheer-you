package com.cheeryou.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cheeryou.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    @Update("UPDATE chat_message SET is_read = 1 WHERE to_user_id = #{userId} AND from_user_id = #{otherUserId} AND is_read = 0")
    void markAsRead(@Param("userId") Long userId, @Param("otherUserId") Long otherUserId);
}
