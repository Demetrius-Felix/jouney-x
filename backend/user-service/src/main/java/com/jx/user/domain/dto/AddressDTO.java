package com.jx.user.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressDTO {
    @NotBlank(message = "收货人不能为空")
    @Size(max = 50)
    private String receiver;
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
    private String province;
    private String city;
    private String district;
    @Size(max = 200, message = "详细地址过长")
    private String detail;
    private Integer isDefault;
}
