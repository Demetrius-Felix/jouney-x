package com.jx.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class HotelDTO {
    private Long id;
    private String name;
    private String city;
    private String district;
    private String address;
    private Integer starLevel;
    private String phone;
    private String coverImage;
    private Double score;
    private Integer reviewCount;
    private Integer status;
    /** 在售房型列表 */
    private List<RoomTypeDTO> roomTypes;
}
