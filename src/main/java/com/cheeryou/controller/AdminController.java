package com.cheeryou.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cheeryou.entity.Category;
import com.cheeryou.service.CategoryService;
import com.cheeryou.entity.Comment;
import com.cheeryou.mapper.CommentMapper;
import com.cheeryou.common.PageResult;
import com.cheeryou.common.Result;
import com.cheeryou.entity.Post;
import com.cheeryou.mapper.PostMapper;
import com.cheeryou.entity.User;
import com.cheeryou.entity.PostVO;
import java.util.List;
import com.cheeryou.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cheeryou/admin")
public class AdminController {

    @Autowired private UserMapper userMapper;
    @Autowired private PostMapper postMapper;
    @Autowired private CommentMapper commentMapper;
    @Autowired private CategoryService categoryService;

    private void checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) throw new IllegalArgumentException("无管理员权限");
    }

    @GetMapping("/dashboard")
    public Result<?> dashboard(HttpServletRequest request) {
        checkAdmin(request);
        long userCount = userMapper.selectCount(null);
        long postCount = postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getStatus, 1));
        long commentCount = commentMapper.selectCount(new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, 1));
        final long uc = userCount, pc = postCount, cc = commentCount;
        return Result.success(new Object(){
            public final long userCount = uc;
            public final long postCount = pc;
            public final long commentCount = cc;
        });
    }

    @GetMapping("/users")
    public Result<PageResult<User>> users(HttpServletRequest request,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        checkAdmin(request);
        Page<User> pg = new Page<>(page, size);
        Page<User> result = userMapper.selectPage(pg,
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreatedAt));
        result.getRecords().forEach(u -> u.setPasswordHash(null));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @PutMapping("/users/{id}/status")
    public Result<?> userStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        checkAdmin(request);
        User u = new User();
        u.setId(id);
        u.setStatus(status);
        userMapper.updateById(u);
        return Result.success();
    }

    @GetMapping("/posts")
    public Result<PageResult<PostVO>> posts(HttpServletRequest request,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String search) {
        checkAdmin(request);
        Page<Post> pg = new Page<>(page, size);
        var qw = new LambdaQueryWrapper<Post>().orderByDesc(Post::getCreatedAt);
        if (status != null) qw.eq(Post::getStatus, status);
        if (search != null && !search.isEmpty()) qw.like(Post::getContent, search);
        Page<Post> result = postMapper.selectPage(pg, qw);
        List<PostVO> vos = result.getRecords().stream().map(p -> {
            PostVO vo = new PostVO();
            vo.setId(p.getId());
            vo.setUserId(p.getUserId());
            vo.setCategoryId(p.getCategoryId());
            vo.setContent(p.getContent());
            vo.setImages(p.getImages());
            vo.setTags(p.getTags());
            vo.setIsAnonymous(p.getIsAnonymous());
            vo.setStatus(p.getStatus());
            vo.setLikeCount(p.getLikeCount());
            vo.setCommentCount(p.getCommentCount());
            vo.setCreatedAt(p.getCreatedAt());
            vo.setUpdatedAt(p.getUpdatedAt());
            User u = userMapper.selectById(p.getUserId());
            vo.setNickname(u != null ? u.getNickname() : null);
            if (p.getCategoryId() != null) {
                com.cheeryou.entity.Category cat = categoryService.getById(p.getCategoryId());
                if (cat != null) vo.setCategoryName(cat.getName());
            }
            return vo;
        }).collect(java.util.stream.Collectors.toList());
        return Result.success(new PageResult<>(vos, result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @PutMapping("/posts/{id}/status")
    public Result<?> updatePostStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        checkAdmin(request);
        Post p = new Post();
        p.setId(id);
        p.setStatus(status);
        postMapper.updateById(p);
        return Result.success();
    }

    @GetMapping("/comments")
    public Result<PageResult<Comment>> comments(HttpServletRequest request,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        checkAdmin(request);
        Page<Comment> pg = new Page<>(page, size);
        Page<Comment> result = commentMapper.selectPage(pg,
                new LambdaQueryWrapper<Comment>().orderByDesc(Comment::getCreatedAt));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @PutMapping("/comments/{id}/status")
    public Result<?> updateCommentStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        checkAdmin(request);
        Comment c = new Comment();
        c.setId(id);
        c.setStatus(status);
        commentMapper.updateById(c);
        return Result.success();
    }

    @GetMapping("/categories")
    public Result<?> categories(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(categoryService.getAll());
    }

    @PostMapping("/categories")
    public Result<?> createCategory(HttpServletRequest request, @RequestBody Category cat) {
        checkAdmin(request);
        categoryService.create(cat.getName(), cat.getIcon(), cat.getSortOrder());
        return Result.success();
    }

    @PutMapping("/categories/{id}")
    public Result<?> updateCategory(HttpServletRequest request, @PathVariable Long id, @RequestBody Category cat) {
        checkAdmin(request);
        categoryService.update(id, cat.getName(), cat.getIcon(), cat.getSortOrder(), cat.getStatus());
        return Result.success();
    }

    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        categoryService.delete(id);
        return Result.success();
    }
}
