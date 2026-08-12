package com.jx.hotel.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomTypeFormDTO {
    @NotBlank(message = "房型名称不能为空")
    @Size(max = 100)
    private String name;
    @Size(max = 20)
    private String bedType;
    @Min(5)
    private Integer area;
    @NotNull(message = "可住人数不能为空")
    @Min(1)
    private Integer capacity;
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    @Size(max = 50)
    private String breakfast;
    private Integer windows;
    @NotNull(message = "总房间数不能为空")
    @Min(1)
    private Integer stock;
}
