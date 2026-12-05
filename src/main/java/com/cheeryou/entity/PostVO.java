package com.cheeryou.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostVO {
    private Long id;
    private Long userId;
    private Long categoryId;
    private String content;
    private String images;
    private String tags;
    private Integer isAnonymous;
    private Integer status;
    private Integer likeCount;
    private Integer commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> imageList;
    private List<String> tagList;
    private String nickname;
    private String avatarUrl;
    private Boolean isLiked;
    private String categoryName;
}
