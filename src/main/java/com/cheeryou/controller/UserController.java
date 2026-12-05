package com.cheeryou.controller;

import com.cheeryou.common.Result;
import com.cheeryou.entity.LoginRequest;
import com.cheeryou.entity.RegisterRequest;
import com.cheeryou.entity.User;
import com.cheeryou.entity.UserVO;
import com.cheeryou.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/cheeryou/user")
public class UserController {

        @Value("${app.upload-dir:./upload}")
    private String uploadDir;

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest req) {
        return Result.success(userService.register(req));
    }

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.success(userService.login(req));
    }

    @GetMapping("/info")
    public Result<UserVO> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getProfile(userId));
    }

    @PutMapping("/info")
    public Result<?> updateInfo(HttpServletRequest request, @RequestBody User user) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateProfile(userId, user.getNickname(), user.getBio());
        return Result.success();
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(HttpServletRequest request,
                                        @RequestParam("file") MultipartFile file) throws IOException {
        Long userId = (Long) request.getAttribute("userId");
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        File dir = new File(uploadDir, "avatars/");
        if (!dir.exists()) dir.mkdirs();
        file.transferTo(new File(dir, fileName));
        String url = "/uploads/avatars/" + fileName;
        userService.updateAvatar(userId, url);
        return Result.success(url);
    }

    @GetMapping("/{userId}")
    public Result<UserVO> getUserInfo(@PathVariable Long userId) {
        return Result.success(userService.getProfile(userId));
    }
}
