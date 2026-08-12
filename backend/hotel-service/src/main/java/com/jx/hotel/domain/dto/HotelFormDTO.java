package com.jx.hotel.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelFormDTO {
    @NotBlank(message = "酒店名称不能为空")
    @Size(max = 100)
    private String name;
    @NotBlank(message = "所在城市不能为空")
    @Size(max = 50)
    private String city;
    private String district;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    @NotNull(message = "星级不能为空")
    @Min(1)
    @Max(5)
    private Integer starLevel;
    @Pattern(regexp = "^$|^[0-9-]{7,20}$", message = "联系电话格式不正确")
    private String phone;
    private String coverImage;
    private String images;
    private String description;
    private String facilities;
}
