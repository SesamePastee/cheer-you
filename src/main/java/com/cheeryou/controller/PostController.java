package com.cheeryou.controller;

import com.cheeryou.common.PageResult;
import com.cheeryou.common.Result;
import com.cheeryou.entity.PostVO;
import com.cheeryou.service.FollowService;
import com.cheeryou.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/cheeryou/post")
public class PostController {

        @Value("${app.upload-dir:./upload}")
    private String uploadDir;

    @Autowired private PostService postService;
    @Autowired private FollowService followService;

    @PostMapping
    public Result<?> create(HttpServletRequest request,
                            @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long categoryId = body.get("categoryId") != null ? Long.valueOf(body.get("categoryId").toString()) : null;
        String content = (String) body.get("content");
        String tags = (String) body.get("tags");
        Integer isAnonymous = body.get("isAnonymous") != null ? Integer.valueOf(body.get("isAnonymous").toString()) : 0;
        String images = (String) body.get("images");
        postService.createPost(userId, categoryId, content, images, tags, isAnonymous);
        return Result.success();
    }

    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null) originalName = ".jpg";
        String ext = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
        String fileName = UUID.randomUUID().toString() + ext;
        File dir = new File(uploadDir, "images/");
        if (!dir.exists()) dir.mkdirs();
        file.transferTo(new File(dir, fileName));
        return Result.success("/uploads/images/" + fileName);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        postService.deletePost(userId, id);
        return Result.success();
    }

    @GetMapping("/square")
    public Result<PageResult<PostVO>> square(HttpServletRequest request,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(postService.getSquare(page, size, userId));
    }

    @GetMapping("/feed")
    public Result<PageResult<PostVO>> feed(HttpServletRequest request,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        List<Long> followeeIds = followService.getFolloweeIds(userId);
        return Result.success(postService.getFeed(page, size, followeeIds, userId));
    }

    @GetMapping("/category/{categoryId}")
    public Result<PageResult<PostVO>> byCategory(HttpServletRequest request,
                                                  @PathVariable Long categoryId,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(postService.getByCategory(page, size, categoryId, userId));
    }

    @GetMapping("/user/{userId}")
    public Result<PageResult<PostVO>> byUser(HttpServletRequest request,
                                              @PathVariable Long userId,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        Long currentUserId = (Long) request.getAttribute("userId");
        return Result.success(postService.getByUser(page, size, userId, currentUserId));
    }

    @GetMapping("/{id}")
    public Result<PostVO> detail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(postService.getById(id, userId));
    }
}