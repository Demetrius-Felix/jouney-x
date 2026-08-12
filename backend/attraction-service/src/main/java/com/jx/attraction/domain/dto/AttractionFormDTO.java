package com.jx.attraction.domain.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AttractionFormDTO {
    private Long categoryId;
    @NotBlank(message = "景点名称不能为空")
    @Size(max = 100)
    private String name;
    @NotBlank(message = "所在城市不能为空")
    @Size(max = 50)
    private String city;
    private String district;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String level;
    private String summary;
    private String detail;
    private String coverImage;
    private String images;
    private String openTime;
    private String closeTime;
    @DecimalMin(value = "0.5", message = "建议游玩时长过短")
    @DecimalMax(value = "12", message = "建议游玩时长过长")
    private BigDecimal avgPlayHour;
}
