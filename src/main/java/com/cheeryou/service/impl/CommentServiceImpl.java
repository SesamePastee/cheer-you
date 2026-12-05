package com.cheeryou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cheeryou.entity.Comment;
import com.cheeryou.entity.Post;
import com.cheeryou.entity.CommentVO;
import com.cheeryou.entity.User;
import com.cheeryou.mapper.CommentMapper;
import com.cheeryou.mapper.PostMapper;
import com.cheeryou.mapper.UserMapper;
import com.cheeryou.service.CommentService;
import com.cheeryou.service.LikeService;
import com.cheeryou.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired private CommentMapper commentMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private PostService postService;
    @Autowired
    private PostMapper postMapper;
    @Autowired private LikeService likeService;

    @Override
    public CommentVO create(Long userId, Long postId, Long parentId, String content) {
        // 检查贴子是否为匿名
        Post post = postMapper.selectById(postId);
        boolean isAnon = post != null && post.getIsAnonymous() == 1;

        Comment c = new Comment();
        c.setPostId(postId);
        c.setUserId(userId);
        c.setParentId(parentId);
        c.setContent(content);
        c.setStatus(1);
        commentMapper.insert(c);
        postService.updateCounts(postId, 0, 1);
        return toVO(c, isAnon);
    }

    @Override
    public void delete(Long userId, Long id) {
        Comment c = commentMapper.selectById(id);
        if (c == null) return;
        Post post = postMapper.selectById(c.getPostId());
        boolean isPostAuthor = post != null && post.getUserId().equals(userId);
        boolean isCommentAuthor = c.getUserId().equals(userId);
        if (!isPostAuthor && !isCommentAuthor) return;
        c.setStatus(0);
        commentMapper.updateById(c);
        int totalDeleted = 1;
        if (c.getParentId() == null) {
            // 删除一级评论时连带删除所有楼中楼
            List<Comment> replies = commentMapper.selectList(
                    new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, id));
            for (Comment r : replies) {
                r.setStatus(0);
                commentMapper.updateById(r);
                totalDeleted++;
            }
        }
        postService.updateCounts(c.getPostId(), 0, -totalDeleted);
    }

    @Override
    public List<CommentVO> getByPost(Long postId, Long userId) {
        List<Comment> all = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getPostId, postId)
                        .eq(Comment::getStatus, 1)
                        .orderByAsc(Comment::getCreatedAt));

        Map<Long, List<Comment>> grouped = all.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Comment::getParentId));

        List<CommentVO> result = new ArrayList<>();
        for (Comment c : all) {
            if (c.getParentId() == null) {
                Post p = postMapper.selectById(c.getPostId());
            boolean isAnon = p != null && p.getIsAnonymous() != null && p.getIsAnonymous() == 1;
            CommentVO vo = toVO(c, isAnon);
                if (userId != null) {
                    vo.setIsLiked(likeService.isLiked(userId, c.getId(), "comment"));
                }
                List<Comment> replies = grouped.get(c.getId());
                if (replies != null) {
                    vo.setReplies(replies.stream().map(r -> toVO(r, isAnon)).toList());
                }
                result.add(vo);
            }
        }
        return result;
    }

    private CommentVO toVO(Comment c, boolean isAnon) {
        CommentVO vo = new CommentVO();
        vo.setId(c.getId());
        vo.setPostId(c.getPostId());
        vo.setUserId(c.getUserId());
        vo.setParentId(c.getParentId());
        vo.setContent(c.getContent());
        vo.setCreatedAt(c.getCreatedAt());
        if (isAnon) {
            vo.setNickname("匿名用户");
            vo.setAvatarUrl(null);
        } else {
            User user = userMapper.selectById(c.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setAvatarUrl(user.getAvatarUrl());
            }
        }
        return vo;
    }
}