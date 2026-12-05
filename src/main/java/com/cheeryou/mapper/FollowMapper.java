package com.cheeryou.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cheeryou.entity.UserFollow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FollowMapper extends BaseMapper<UserFollow> {
    @Select("SELECT followee_id FROM user_follow WHERE follower_id = #{followerId}")
    List<Long> selectFolloweeIds(Long followerId);
}
