package com.cheeryou.service;

import com.cheeryou.entity.CommentVO;
import java.util.List;

public interface CommentService {
    CommentVO create(Long userId, Long postId, Long parentId, String content);
    void delete(Long userId, Long id);
    List<CommentVO> getByPost(Long postId, Long userId);
}