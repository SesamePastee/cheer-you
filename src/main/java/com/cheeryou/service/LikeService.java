package com.cheeryou.service;

public interface LikeService {
    boolean isLiked(Long userId, Long targetId, String targetType);
    boolean toggle(Long userId, Long targetId, String targetType);
    java.util.List<Long> getLikedPostIds(Long userId);
}