package com.cheeryou.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cheeryou.common.PageResult;
import com.cheeryou.entity.Category;
import com.cheeryou.entity.Post;
import com.cheeryou.entity.PostVO;
import com.cheeryou.entity.User;
import com.cheeryou.mapper.CategoryMapper;
import com.cheeryou.mapper.PostMapper;
import com.cheeryou.mapper.UserMapper;
import com.cheeryou.service.LikeService;
import com.cheeryou.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired private PostMapper postMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private CategoryMapper categoryMapper;
    @Autowired private LikeService likeService;

    @Override
    public PageResult<PostVO> getSquare(int page, int size, Long userId) {
        Page<Post> pg = new Page<>(page, size);
        Page<Post> result = postMapper.selectPage(pg, new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 1).orderByDesc(Post::getCreatedAt));
        return toPageResult(result, userId);
    }

    @Override
    public PageResult<PostVO> getFeed(int page, int size, List<Long> followeeIds, Long userId) {
        if (followeeIds == null || followeeIds.isEmpty())
            return new PageResult<>(List.of(), 0, page, size);
        followeeIds = new java.util.ArrayList<>(followeeIds);
        Page<Post> pg = new Page<>(page, size);
        Page<Post> result = postMapper.selectPage(pg, new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 1).eq(Post::getIsAnonymous, 0).in(Post::getUserId, followeeIds).orderByDesc(Post::getCreatedAt));
        return toPageResult(result, userId);
    }

    @Override
    public PageResult<PostVO> getByCategory(int page, int size, Long categoryId, Long userId) {
        Page<Post> pg = new Page<>(page, size);
        Page<Post> result = postMapper.selectPage(pg, new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 1).eq(Post::getCategoryId, categoryId).orderByDesc(Post::getCreatedAt));
        return toPageResult(result, userId);
    }

    @Override
    public PageResult<PostVO> getUserPosts(Long targetUserId, int page, int size, Long currentUserId) {
        Page<Post> pg = new Page<>(page, size);
        Page<Post> result = postMapper.selectPage(pg, new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, targetUserId).eq(Post::getStatus, 1).orderByDesc(Post::getCreatedAt));
        return toPageResult(result, currentUserId);
    }

    @Override
    public PostVO getById(Long postId, Long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() != 1) throw new IllegalArgumentException("动态不存在");
        return convertToVO(post, userId);
    }

    @Override
    public void create(Post post) {
        postMapper.insert(post);
    }

    @Override
    public void updateCounts(Long postId, int likeDelta, int commentDelta) {
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setLikeCount(Math.max(0, post.getLikeCount() + likeDelta));
            post.setCommentCount(Math.max(0, post.getCommentCount() + commentDelta));
            postMapper.updateById(post);
        }
    }

    @Override
    public void createPost(Long userId, Long categoryId, String content, String images, String tags, Integer isAnonymous) {
        Post post = new Post();
        post.setUserId(userId);
        post.setCategoryId(categoryId);
        post.setContent(content);
        post.setImages(images);
        post.setTags(tags);
        post.setIsAnonymous(isAnonymous);
        post.setStatus(1);
        post.setLikeCount(0);
        post.setCommentCount(0);
        postMapper.insert(post);
    }

    @Override
    public void deletePost(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post != null && post.getUserId().equals(userId)) {
            post.setStatus(0);
            postMapper.updateById(post);
        }
    }

    @Override
    public PageResult<PostVO> getLikedPosts(int page, int size, java.util.List<Long> ids, Long userId) {
        Page<Post> pg = new Page<>(page, size);
        Page<Post> result = postMapper.selectPage(pg, new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 1).in(Post::getId, ids).orderByDesc(Post::getCreatedAt));
        return toPageResult(result, userId);
    }

    @Override
    public PageResult<PostVO> getByUser(int page, int size, Long targetUserId, Long currentUserId) {
        return getUserPosts(targetUserId, page, size, currentUserId);
    }

    private PageResult<PostVO> toPageResult(Page<Post> page, Long userId) {
        List<PostVO> list = page.getRecords().stream().map(p -> convertToVO(p, userId)).toList();
        return new PageResult<>(list, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private PostVO convertToVO(Post post, Long currentUserId) {
        PostVO vo = new PostVO();
        BeanUtil.copyProperties(post, vo);
        if (StrUtil.isNotBlank(post.getImages())) vo.setImageList(Arrays.asList(post.getImages().split(",")));
        if (StrUtil.isNotBlank(post.getTags())) vo.setTagList(Arrays.asList(post.getTags().split(",")));
        if (post.getIsAnonymous() == 1) {
            vo.setNickname("匿名用户"); vo.setAvatarUrl(null);
        } else {
            User user = userMapper.selectById(post.getUserId());
            if (user != null) { vo.setNickname(user.getNickname()); vo.setAvatarUrl(user.getAvatarUrl()); }
        }
        if (post.getCategoryId() != null) {
            Category cat = categoryMapper.selectById(post.getCategoryId());
            if (cat != null) vo.setCategoryName(cat.getName());
        }
        if (currentUserId != null) vo.setIsLiked(likeService.isLiked(currentUserId, post.getId(), "post"));
        return vo;
    }
}