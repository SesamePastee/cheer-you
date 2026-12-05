package com.cheeryou.service;

import com.cheeryou.common.PageResult;
import com.cheeryou.entity.Notification;

public interface NotificationService {
    PageResult<Notification> getByUserId(Long userId, int page, int size);
    long getUnreadCount(Long userId);
    void readAll(Long userId);
    void create(Long userId, String type, String content, Long relatedId);
}