package com.cheeryou.controller;

import com.cheeryou.common.Result;
import com.cheeryou.entity.User;
import com.cheeryou.service.FollowService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cheeryou/follow")
public class FollowController {

    @Autowired private FollowService followService;

    @PostMapping("/{userId}")
    public Result<?> follow(HttpServletRequest request, @PathVariable Long userId) {
        Long followerId = (Long) request.getAttribute("userId");
        followService.follow(followerId, userId);
        return Result.success();
    }

    @DeleteMapping("/{userId}")
    public Result<?> unfollow(HttpServletRequest request, @PathVariable Long userId) {
        Long followerId = (Long) request.getAttribute("userId");
        followService.unfollow(followerId, userId);
        return Result.success();
    }

    @GetMapping("/status/{userId}")
    public Result<Boolean> status(HttpServletRequest request, @PathVariable Long userId) {
        Long followerId = (Long) request.getAttribute("userId");
        return Result.success(followService.isFollowing(followerId, userId));
    }

    @GetMapping("/count/{userId}")
    public Result<?> count(@PathVariable Long userId) {
        return Result.success(new Object(){
            public final long followers = followService.getFollowerCount(userId);
            public final long following = followService.getFollowingCount(userId);
        });
    }

    @GetMapping("/followers/{userId}")
    public Result<List<User>> followers(@PathVariable Long userId) {
        return Result.success(followService.getFollowers(userId));
    }

    @GetMapping("/following/{userId}")
    public Result<List<User>> following(@PathVariable Long userId) {
        return Result.success(followService.getFollowing(userId));
    }
}
