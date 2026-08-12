package com.jx.search.domain.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("search_doc")
public class SearchDoc {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1景点 2酒店 3交通 */
    private Integer docType;
    private Long refId;
    private String title;
    private String subTitle;
    private String city;
    private String coverImage;
    private BigDecimal price;
    private BigDecimal score;
    private Integer reviewCount;
    private String tags;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime updateTime;
}
