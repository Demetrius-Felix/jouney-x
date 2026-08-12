package com.jx.user.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TravelerDTO {
    @NotBlank(message = "旅客姓名不能为空")
    @Size(max = 50)
    private String name;
    /** 0身份证 1护照 */
    private Integer idCardType = 0;
    @NotBlank(message = "证件号码不能为空")
    @Size(max = 30)
    private String idCard;
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
    private Integer isDefault;
}
