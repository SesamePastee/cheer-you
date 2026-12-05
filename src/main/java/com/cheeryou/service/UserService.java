package com.cheeryou.service;

import com.cheeryou.entity.LoginRequest;
import com.cheeryou.entity.RegisterRequest;
import com.cheeryou.entity.UserVO;

public interface UserService {
    UserVO register(RegisterRequest req);
    UserVO login(LoginRequest req);
    UserVO getProfile(Long userId);
    void updateProfile(Long userId, String nickname, String bio);
    void updateAvatar(Long userId, String avatarUrl);
}