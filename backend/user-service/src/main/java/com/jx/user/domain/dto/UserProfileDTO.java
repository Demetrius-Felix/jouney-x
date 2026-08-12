package com.jx.user.domain.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserProfileDTO {
    @Size(max = 50, message = "昵称过长")
    private String nickname;
    @Size(max = 500, message = "头像地址过长")
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    @Size(max = 50, message = "城市过长")
    private String city;
}
