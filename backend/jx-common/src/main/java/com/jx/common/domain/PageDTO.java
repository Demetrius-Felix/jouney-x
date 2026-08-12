package com.jx.common.domain;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.List;

@Data
public class PageDTO<T> {
    private Long total;
    private Long pages;
    private List<T> list;
    private Integer pageNum;
    private Integer pageSize;

    public static <T> PageDTO<T> of(Page<T> p) {
        PageDTO<T> dto = new PageDTO<>();
        dto.setTotal(p.getTotal());
        dto.setPages(p.getPages());
        dto.setList(p.getRecords());
        dto.setPageNum((int) p.getCurrent());
        dto.setPageSize((int) p.getSize());
        return dto;
    }

    public static <T> PageDTO<T> of(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        PageDTO<T> dto = new PageDTO<>();
        dto.setList(list);
        dto.setTotal(total);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        dto.setPages(total == null || pageSize == null || pageSize == 0 ? 0L : (total + pageSize - 1) / pageSize);
        return dto;
    }
}
