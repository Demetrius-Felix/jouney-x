package com.jx.itinerary.domain.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ItineraryVO {
    private Long id;
    private Long userId;
    private String title;
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private Integer status;
    private Integer shared;
    private String coverImage;
    private java.time.LocalDateTime createTime;
    private List<ItemVO> items;
}
