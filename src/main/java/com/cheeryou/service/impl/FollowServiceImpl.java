package com.cheeryou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cheeryou.entity.User;
import com.cheeryou.entity.UserFollow;
import com.cheeryou.mapper.FollowMapper;
import com.cheeryou.mapper.UserMapper;
import com.cheeryou.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired private FollowMapper followMapper;
    @Autowired private UserMapper userMapper;

    @Override
    public void follow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) return;
        Long count = followMapper.selectCount(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFolloweeId, followeeId));
        if (count == 0) {
            UserFollow uf = new UserFollow();
            uf.setFollowerId(followerId);
            uf.setFolloweeId(followeeId);
            followMapper.insert(uf);
        }
    }

    @Override
    public void unfollow(Long followerId, Long followeeId) {
        followMapper.delete(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFolloweeId, followeeId));
    }

    @Override
    public boolean isFollowing(Long followerId, Long followeeId) {
        Long count = followMapper.selectCount(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFolloweeId, followeeId));
        return count > 0;
    }

    @Override
    public Map<String, Integer> getCount(Long userId) {
        Map<String, Integer> map = new HashMap<>();
        map.put("following", Math.toIntExact(followMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>().eq(UserFollow::getFollowerId, userId))));
        map.put("followers", Math.toIntExact(followMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>().eq(UserFollow::getFolloweeId, userId))));
        return map;
    }

    @Override
    public List<Long> getFolloweeIds(Long userId) {
        return followMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, userId)
                        .select(UserFollow::getFolloweeId))
                .stream().map(UserFollow::getFolloweeId).toList();
    }

    @Override
    public long getFollowerCount(Long userId) {
        return followMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>().eq(UserFollow::getFolloweeId, userId));
    }

    @Override
    public long getFollowingCount(Long userId) {
        return followMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>().eq(UserFollow::getFollowerId, userId));
    }

    @Override
    public List<User> getFollowers(Long userId) {
        List<Long> ids = followMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFolloweeId, userId)
                        .select(UserFollow::getFollowerId))
                .stream().map(UserFollow::getFollowerId).toList();
        return ids.isEmpty() ? List.of() : userMapper.selectBatchIds(ids);
    }

    @Override
    public List<User> getFollowing(Long userId) {
        List<Long> ids = followMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, userId)
                        .select(UserFollow::getFolloweeId))
                .stream().map(UserFollow::getFolloweeId).toList();
        return ids.isEmpty() ? List.of() : userMapper.selectBatchIds(ids);
    }
}