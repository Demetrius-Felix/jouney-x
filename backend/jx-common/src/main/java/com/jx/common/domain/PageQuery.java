package com.jx.common.domain;

import lombok.Data;

@Data
public class PageQuery {
    private Integer page = 1;
    private Integer pageSize = 20;
    private String sortBy;
    private Boolean isAsc = false;
}
