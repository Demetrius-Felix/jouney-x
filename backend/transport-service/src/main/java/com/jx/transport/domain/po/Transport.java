package com.jx.transport.domain.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("transport")
public class Transport {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1航班 2火车 */
    private Integer type;
    private String code;
    private String fromCity;
    private String toCity;
    private String fromStation;
    private String toStation;
    private LocalDateTime departTime;
    private LocalDateTime arriveTime;
    private Integer durationMin;
    private String carrier;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
