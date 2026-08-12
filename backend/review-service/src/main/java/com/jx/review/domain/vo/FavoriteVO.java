package com.jx.review.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteVO {
    private Long id;
    private Integer targetType;
    private Long targetId;
    private String targetName;
    private String coverImage;
    private LocalDateTime createTime;
}
