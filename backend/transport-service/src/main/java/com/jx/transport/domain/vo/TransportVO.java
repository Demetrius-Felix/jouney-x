package com.jx.transport.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransportVO {
    private Long id;
    private Integer type;
    private String typeDesc;
    private String code;
    private String fromCity;
    private String toCity;
    private String fromStation;
    private String toStation;
    private LocalDateTime departTime;
    private LocalDateTime arriveTime;
    private Integer durationMin;
    private String carrier;
    private Integer status;
    /** 最低票价 */
    private BigDecimal minPrice;
    private List<SeatVO> seats;
}
