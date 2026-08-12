package com.jx.review.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewVO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private Integer targetType;
    private Long targetId;
    private String targetName;
    private Integer rating;
    private String content;
    private String images;
    private Integer likeCount;
    /** 当前用户是否已点赞 */
    private Boolean liked;
    private LocalDateTime createTime;
}
