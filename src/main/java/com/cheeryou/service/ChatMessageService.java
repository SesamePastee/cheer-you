package com.cheeryou.service;

import com.cheeryou.common.PageResult;
import com.cheeryou.entity.ChatMessage;
import java.util.List;

public interface ChatMessageService {
    PageResult<ChatMessage> getConversation(Long userId, Long otherUserId, int page, int size);
    ChatMessage sendMessage(Long fromUserId, Long toUserId, String content);
    long getUnreadCount(Long userId);
    List<Long> getConversationPartners(Long userId);
    List<ChatMessage> list();
    List<ChatMessage> getMessagesInvolvingUser(Long userId);
}