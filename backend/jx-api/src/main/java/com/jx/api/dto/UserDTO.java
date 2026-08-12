package com.jx.api.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserDTO {
    private Long id;
    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String city;
    private Integer level;
    private Integer points;
    private Integer status;
}
