package com.cheeryou.controller;

import com.cheeryou.common.Result;
import com.cheeryou.entity.CommentVO;
import com.cheeryou.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cheeryou/comment")
public class CommentController {

    @Autowired private CommentService commentService;

    @PostMapping
    public Result<CommentVO> create(HttpServletRequest request,
                                    @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long postId = Long.valueOf(body.get("postId").toString());
        Long parentId = body.get("parentId") != null ? Long.valueOf(body.get("parentId").toString()) : null;
        String content = (String) body.get("content");
        return Result.success(commentService.create(userId, postId, parentId, content));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        commentService.delete(userId, id);
        return Result.success();
    }

    @GetMapping("/post/{postId}")
    public Result<List<CommentVO>> list(HttpServletRequest request, @PathVariable Long postId) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(commentService.getByPost(postId, userId));
    }
}