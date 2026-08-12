package com.jx.review.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FavoriteDTO {
    /** 1景点 2酒店 */
    @NotNull(message = "目标类型不能为空")
    @Min(1)
    @Max(2)
    private Integer targetType;
    @NotNull(message = "目标ID不能为空")
    private Long targetId;
    @Size(max = 100)
    private String targetName;
    @Size(max = 500)
    private String coverImage;
}
