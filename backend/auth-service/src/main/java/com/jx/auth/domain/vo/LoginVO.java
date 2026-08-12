package com.jx.auth.domain.vo;

import lombok.Data;

@Data
public class LoginVO {
    private Long userId;
    private String username;
    private Integer role;
    private String accessToken;
    private String refreshToken;
}
