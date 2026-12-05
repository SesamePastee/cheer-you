package com.cheeryou.service;

import com.cheeryou.entity.User;
import java.util.List;
import java.util.Map;

public interface FollowService {
    void follow(Long followerId, Long followeeId);
    void unfollow(Long followerId, Long followeeId);
    boolean isFollowing(Long followerId, Long followeeId);
    Map<String, Integer> getCount(Long userId);
    List<Long> getFolloweeIds(Long userId);
    long getFollowerCount(Long userId);
    long getFollowingCount(Long userId);
    List<User> getFollowers(Long userId);
    List<User> getFollowing(Long userId);
}