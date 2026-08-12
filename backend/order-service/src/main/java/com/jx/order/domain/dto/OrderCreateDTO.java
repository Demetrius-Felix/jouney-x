package com.jx.order.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderCreateDTO {
    /** 1门票 2酒店 3交通 */
    @NotNull(message = "订单类型不能为空")
    private Integer type;

    @NotNull(message = "供应方不能为空")
    private Long supplierId;

    @NotBlank(message = "联系人不能为空")
    @Size(max = 50)
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String contactPhone;

    @Size(max = 255)
    private String remark;

    @NotEmpty(message = "订单明细不能为空")
    private List<@Valid OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "SKU不能为空")
        private Long skuId;
        @NotNull(message = "数量不能为空")
        @Min(1)
        private Integer quantity;
        /** 使用日期(酒店入住日/出行日)，酒店订单必填 */
        private LocalDate useDate;
    }
}
