package com.cheeryou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cheeryou.common.PageResult;
import com.cheeryou.config.ChatWebSocketHandler;
import com.cheeryou.entity.ChatMessage;
import com.cheeryou.mapper.ChatMessageMapper;
import com.cheeryou.service.ChatMessageService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Override
    public PageResult<ChatMessage> getConversation(Long userId, Long otherUserId, int page, int size) {
        baseMapper.markAsRead(userId, otherUserId);
        Page<ChatMessage> pg = new Page<>(page, size);
        Page<ChatMessage> result = page(pg, new LambdaQueryWrapper<ChatMessage>()
                .and(w -> w.eq(ChatMessage::getFromUserId, userId).eq(ChatMessage::getToUserId, otherUserId)
                        .or().eq(ChatMessage::getFromUserId, otherUserId).eq(ChatMessage::getToUserId, userId))
                .orderByAsc(ChatMessage::getCreatedAt));
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public ChatMessage sendMessage(Long fromUserId, Long toUserId, String content) {
        ChatMessage msg = new ChatMessage();
        msg.setFromUserId(fromUserId);
        msg.setToUserId(toUserId);
        msg.setContent(content);
        msg.setIsRead(0);
        save(msg);
        String wsMsg = String.format(
            "{\"type\":\"new_message\",\"data\":{\"id\":%d,\"fromUserId\":%d,\"content\":\"%s\",\"createdAt\":\"%s\"}}",
            msg.getId(), msg.getFromUserId(), msg.getContent(), msg.getCreatedAt());
        ChatWebSocketHandler.sendToUser(msg.getToUserId(), wsMsg);
        return msg;
    }

    @Override
    public long getUnreadCount(Long userId) {
        return count(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getToUserId, userId)
                .eq(ChatMessage::getIsRead, 0));
    }

    @Override
    public List<Long> getConversationPartners(Long userId) {
        return list(new LambdaQueryWrapper<ChatMessage>()
                .select(ChatMessage::getToUserId)
                .eq(ChatMessage::getFromUserId, userId)
                .groupBy(ChatMessage::getToUserId))
                .stream().map(ChatMessage::getToUserId).toList();
    }

    @Override
    public List<ChatMessage> list() {
        return super.list();
    }

    @Override
    public List<ChatMessage> getMessagesInvolvingUser(Long userId) {
        return list(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getFromUserId, userId)
                .or()
                .eq(ChatMessage::getToUserId, userId)
                .orderByAsc(ChatMessage::getCreatedAt));
    }
}