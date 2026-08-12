package com.jx.api.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransportDTO {
    private Long id;
    /** 1航班 2火车 */
    private Integer type;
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
    /** 在售舱位/座位列表 */
    private List<SeatDTO> seats;
}
