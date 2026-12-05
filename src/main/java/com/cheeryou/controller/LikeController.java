package com.cheeryou.controller;

import com.cheeryou.common.Result;
import com.cheeryou.service.LikeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cheeryou/like")
public class LikeController {

    @Autowired private LikeService likeService;
    @Autowired private com.cheeryou.service.PostService postService;

    @GetMapping("/liked-posts")
    public Result<com.cheeryou.common.PageResult<com.cheeryou.entity.PostVO>> likedPosts(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute("userId");
        java.util.List<Long> ids = likeService.getLikedPostIds(userId);
        if (ids.isEmpty()) return Result.success(new com.cheeryou.common.PageResult<>(java.util.List.of(), 0, page, size));
        return Result.success(postService.getLikedPosts(page, size, ids, userId));
    }

    @PostMapping("/toggle")
    public Result<Boolean> toggle(HttpServletRequest request,
                                   @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long targetId = Long.valueOf(body.get("targetId").toString());
        String targetType = (String) body.get("targetType");
        boolean liked = likeService.toggle(userId, targetId, targetType);
        return Result.success(liked);
    }
}