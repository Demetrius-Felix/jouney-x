package com.jx.itinerary.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ItemCreateDTO {
    @NotNull(message = "天数不能为空")
    @Min(1)
    @Max(30)
    private Integer dayNo;
    @NotNull(message = "类型不能为空")
    @Min(1)
    @Max(4)
    private Integer itemType;
    private Long refId;
    @NotBlank(message = "名称不能为空")
    @Size(max = 100)
    private String name;
    @Size(max = 200)
    private String address;
    private String coverImage;
    @Size(max = 10)
    private String startTime;
    @Min(0)
    private Integer durationMin;
    @Size(max = 500)
    private String remark;
}
