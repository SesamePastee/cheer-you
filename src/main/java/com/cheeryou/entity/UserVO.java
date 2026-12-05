package com.cheeryou.entity;

import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String token;
}
