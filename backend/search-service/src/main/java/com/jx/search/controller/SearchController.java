package com.jx.search.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.search.domain.vo.DocVO;
import com.jx.search.domain.vo.HotWordVO;
import com.jx.search.service.ISearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final ISearchService searchService;

    @GetMapping
    public Result<PageDTO<DocVO>> search(@RequestParam(required = false) String q,
                                         @RequestParam(required = false) String city,
                                         @RequestParam(required = false) Integer type,
                                         PageQuery pageQuery) {
        return Result.ok(searchService.search(q, city, type, pageQuery));
    }

    @GetMapping("/suggest")
    public Result<List<String>> suggest(@RequestParam("q") String q,
                                        @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return Result.ok(searchService.suggest(q, Math.min(limit, 20)));
    }

    @GetMapping("/hot")
    public Result<List<HotWordVO>> hot() {
        return Result.ok(searchService.hotWords());
    }

    @GetMapping("/history")
    public Result<List<String>> history() {
        return Result.ok(searchService.myHistory());
    }

    @DeleteMapping("/history")
    public Result<Void> clearHistory() {
        searchService.clearHistory();
        return Result.ok();
    }
}
