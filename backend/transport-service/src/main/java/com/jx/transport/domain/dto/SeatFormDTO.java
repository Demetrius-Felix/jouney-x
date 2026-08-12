package com.jx.transport.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeatFormDTO {
    @NotBlank(message = "舱位名称不能为空")
    @Size(max = 20)
    private String seatType;
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    @NotNull(message = "总库存不能为空")
    @Min(0)
    private Integer totalStock;
}
