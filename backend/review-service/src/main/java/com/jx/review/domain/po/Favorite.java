package com.jx.review.domain.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("favorite")
public class Favorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 1景点 2酒店 */
    private Integer targetType;
    private Long targetId;
    private String targetName;
    private String coverImage;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
