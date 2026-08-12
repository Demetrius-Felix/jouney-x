package com.jx.search.controller;

import com.jx.common.domain.Result;
import com.jx.search.service.ISearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 索引管理（网关拦截 /api/admin/** 仅管理员可访问）
 */
@RestController
@RequestMapping("/admin/search")
@RequiredArgsConstructor
public class AdminSearchController {

    private final ISearchService searchService;

    /** 手动同步索引: type=1景点 2酒店 3交通, 不传则全量 */
    @PostMapping("/sync")
    public Result<Void> sync(@RequestParam(value = "type", required = false) Integer type) {
        searchService.sync(type);
        return Result.ok();
    }
}
