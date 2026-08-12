package com.jx.user.domain.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserVO {
    private Long id;
    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String city;
    private Integer level;
    private Integer points;
}
