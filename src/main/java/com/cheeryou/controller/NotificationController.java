package com.cheeryou.controller;

import com.cheeryou.common.PageResult;
import com.cheeryou.common.Result;
import com.cheeryou.entity.Notification;
import com.cheeryou.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cheeryou/notification")
public class NotificationController {

    @Autowired private NotificationService notificationService;

    @GetMapping
    public Result<PageResult<Notification>> list(HttpServletRequest request,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(notificationService.getByUserId(userId, page, size));
    }

    @PutMapping("/read-all")
    public Result<?> readAll(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        notificationService.readAll(userId);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Long> unreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(notificationService.getUnreadCount(userId));
    }
}
