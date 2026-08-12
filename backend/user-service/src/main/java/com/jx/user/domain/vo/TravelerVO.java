package com.jx.user.domain.vo;

import lombok.Data;

@Data
public class TravelerVO {
    private Long id;
    private String name;
    private Integer idCardType;
    private String idCard;
    private String phone;
    private Integer isDefault;
}
