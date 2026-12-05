package com.cheeryou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cheeryou.entity.Like;
import com.cheeryou.mapper.LikeMapper;
import com.cheeryou.service.LikeService;
import com.cheeryou.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired private LikeMapper likeMapper;
    @Autowired @Lazy private PostService postService;

    @Override
    public boolean isLiked(Long userId, Long targetId, String targetType) {
        Long count = likeMapper.selectCount(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetId, targetId)
                .eq(Like::getTargetType, targetType));
        return count > 0;
    }

    @Override
    public java.util.List<Long> getLikedPostIds(Long userId) {
        return likeMapper.selectList(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, "post")
                .select(Like::getTargetId))
                .stream().map(Like::getTargetId).toList();
    }

    @Override
    public boolean toggle(Long userId, Long targetId, String targetType) {
        Like existing = likeMapper.selectOne(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetId, targetId)
                .eq(Like::getTargetType, targetType));
        if (existing != null) {
            likeMapper.deleteById(existing.getId());
            postService.updateCounts(targetId, -1, 0);
            return false;
        } else {
            Like pl = new Like();
            pl.setUserId(userId);
            pl.setTargetId(targetId);
            pl.setTargetType(targetType);
            likeMapper.insert(pl);
            postService.updateCounts(targetId, 1, 0);
            return true;
        }
    }
}