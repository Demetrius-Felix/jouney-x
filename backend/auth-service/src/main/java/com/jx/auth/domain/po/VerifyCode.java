package com.jx.auth.domain.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("auth_verify_code")
public class VerifyCode {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String scene;
    private String target;
    private String channel;
    private String code;
    private LocalDateTime expireTime;
    /** 0未使用 1已使用 */
    private Integer used;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
