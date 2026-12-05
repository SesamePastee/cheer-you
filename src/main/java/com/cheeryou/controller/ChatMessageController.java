package com.cheeryou.controller;

import com.cheeryou.common.PageResult;
import com.cheeryou.common.Result;
import com.cheeryou.entity.ChatMessage;
import com.cheeryou.entity.User;
import com.cheeryou.mapper.UserMapper;
import com.cheeryou.service.ChatMessageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/cheeryou/chat")
public class ChatMessageController {

    @Autowired
    private ChatMessageService chatMessageService;
    @Autowired
    private UserMapper userMapper;

    // 发送消息
    @PostMapping("/send")
    public Result<ChatMessage> send(HttpServletRequest request,
                                    @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long toUserId = Long.valueOf(body.get("toUserId").toString());
        String content = (String) body.get("content");
        ChatMessage msg = chatMessageService.sendMessage(userId, toUserId, content);
        return Result.success(msg);
    }

    // 获取聊天记录
    @GetMapping("/conversation/{otherUserId}")
    public Result<PageResult<ChatMessage>> conversation(HttpServletRequest request,
                                                         @PathVariable Long otherUserId,
                                                         @RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "50") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(chatMessageService.getConversation(userId, otherUserId, page, size));
    }

    // 获取未读消息数
    @GetMapping("/unread-count")
    public Result<Long> unreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(chatMessageService.getUnreadCount(userId));
    }

    // 获取会话列表
    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> conversations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ChatMessage> all = chatMessageService.getMessagesInvolvingUser(userId);
        // 只保留涉及当前用户的消息
        Map<Long, ChatMessage> latest = new HashMap<>();
        Map<Long, Integer> unreads = new HashMap<>();
        for (ChatMessage msg : all) {
            Long otherId = msg.getFromUserId().equals(userId) ? msg.getToUserId() : msg.getFromUserId();
            ChatMessage prev = latest.get(otherId);
            if (prev == null || msg.getCreatedAt().isAfter(prev.getCreatedAt())) {
                latest.put(otherId, msg);
            }
            if (msg.getToUserId().equals(userId) && msg.getIsRead() == 0) {
                unreads.merge(otherId, 1, Integer::sum);
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, ChatMessage> entry : latest.entrySet()) {
            Long otherId = entry.getKey();
            ChatMessage lastMsg = entry.getValue();
            User u = userMapper.selectById(otherId);
            if (u == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("userId", otherId);
            item.put("nickname", u.getNickname());
            item.put("avatarUrl", u.getAvatarUrl());
            item.put("lastContent", lastMsg.getContent());
            item.put("lastTime", lastMsg.getCreatedAt());
            item.put("unreadCount", unreads.getOrDefault(otherId, 0));
            result.add(item);
        }
        result.sort((a, b) -> ((java.time.LocalDateTime) b.get("lastTime")).compareTo((java.time.LocalDateTime) a.get("lastTime")));
        return Result.success(result);
    }
}
