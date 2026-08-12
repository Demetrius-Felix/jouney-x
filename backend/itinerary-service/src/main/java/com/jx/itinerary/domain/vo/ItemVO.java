package com.jx.itinerary.domain.vo;

import lombok.Data;

@Data
public class ItemVO {
    private Long id;
    private Integer dayNo;
    private Integer sort;
    private Integer itemType;
    private String itemTypeDesc;
    private Long refId;
    private String name;
    private String address;
    private String coverImage;
    private String startTime;
    private Integer durationMin;
    private String remark;
}
