package com.cheeryou.entity;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class CommentVO {
    private Long id;
    private Long postId;
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private Long parentId;
    private String content;
    private Boolean isLiked;
    private LocalDateTime createdAt;
    private List<CommentVO> replies;
}
