package com.cheeryou.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cheeryou.common.JwtUtil;
import com.cheeryou.entity.LoginRequest;
import com.cheeryou.entity.RegisterRequest;
import com.cheeryou.entity.User;
import com.cheeryou.entity.UserVO;
import com.cheeryou.mapper.UserMapper;
import com.cheeryou.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired private UserMapper userMapper;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private BCryptPasswordEncoder passwordEncoder;

    @Override
    public UserVO register(RegisterRequest req) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, req.getPhone()));
        if (count > 0) throw new IllegalArgumentException("该手机号已注册");

        User user = new User();
        user.setPhone(req.getPhone());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname());
        user.setRole("user");
        user.setStatus(1);
        userMapper.insert(user);
        return buildUserVO(user);
    }

    @Override
    public UserVO login(LoginRequest req) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, req.getPhone()));
        if (user == null) throw new IllegalArgumentException("手机号未注册");
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash()))
            throw new IllegalArgumentException("密码错误");
        if (user.getStatus() == 0) throw new IllegalArgumentException("账号已被封禁");
        return buildUserVO(user);
    }

    @Override
    public UserVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new IllegalArgumentException("用户不存在");
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void updateProfile(Long userId, String nickname, String bio) {
        User user = new User();
        user.setId(userId);
        user.setNickname(nickname);
        user.setBio(bio);
        userMapper.updateById(user);
    }

    @Override
    public void updateAvatar(Long userId, String avatarUrl) {
        User user = new User();
        user.setId(userId);
        user.setAvatarUrl(avatarUrl);
        userMapper.updateById(user);
    }

    private UserVO buildUserVO(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        vo.setToken(jwtUtil.generateToken(user.getId(), user.getRole()));
        return vo;
    }
}