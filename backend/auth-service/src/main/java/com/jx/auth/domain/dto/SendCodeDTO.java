package com.jx.auth.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SendCodeDTO {
    @NotBlank(message = "接收方不能为空")
    @Pattern(regexp = "^1\\d{10}$|^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$", message = "请输入正确的手机号或邮箱")
    private String target;

    /** REGISTER / LOGIN / RESET */
    @NotBlank(message = "场景不能为空")
    private String scene;

    /** SMS / EMAIL */
    private String channel = "SMS";
}
