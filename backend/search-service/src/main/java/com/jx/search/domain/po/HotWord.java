package com.jx.search.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("search_hot_word")
public class HotWord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String word;
    private Integer searchCount;
    private LocalDateTime updateTime;
}
