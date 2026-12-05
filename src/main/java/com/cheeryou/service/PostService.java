package com.cheeryou.service;

import com.cheeryou.common.PageResult;
import com.cheeryou.entity.PostVO;
import com.cheeryou.entity.Post;
import java.util.List;

public interface PostService {
    PageResult<PostVO> getSquare(int page, int size, Long userId);
    PageResult<PostVO> getFeed(int page, int size, List<Long> followeeIds, Long userId);
    PageResult<PostVO> getByCategory(int page, int size, Long categoryId, Long userId);
    PageResult<PostVO> getUserPosts(Long targetUserId, int page, int size, Long currentUserId);
    PostVO getById(Long postId, Long userId);
    void create(Post post);
    void updateCounts(Long postId, int likeDelta, int commentDelta);
    void createPost(Long userId, Long categoryId, String content, String images, String tags, Integer isAnonymous);
    void deletePost(Long userId, Long postId);
    PageResult<PostVO> getByUser(int page, int size, Long targetUserId, Long currentUserId);
    PageResult<PostVO> getLikedPosts(int page, int size, java.util.List<Long> ids, Long userId);
}