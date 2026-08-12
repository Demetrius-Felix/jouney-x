package com.jx.order.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private Integer type;
    private String typeDesc;
    private Long supplierId;
    private String supplierName;
    private String title;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private Integer status;
    private String statusDesc;
    private String contactName;
    private String contactPhone;
    private LocalDateTime payTime;
    private LocalDateTime finishTime;
    private LocalDateTime cancelTime;
    private String remark;
    private LocalDateTime createTime;
    private List<OrderDetailVO> details;

    @Data
    public static class OrderDetailVO {
        private Long id;
        private Long skuId;
        private String skuName;
        private BigDecimal skuPrice;
        private Integer quantity;
        private BigDecimal subTotal;
        private LocalDate useDate;
    }
}
