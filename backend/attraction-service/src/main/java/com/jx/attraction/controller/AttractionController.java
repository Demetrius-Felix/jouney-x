package com.jx.attraction.controller;

import com.jx.attraction.domain.vo.AttractionVO;
import com.jx.attraction.domain.vo.CategoryVO;
import com.jx.attraction.service.IAttractionService;
import com.jx.attraction.service.ICategoryService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/attractions")
@RequiredArgsConstructor
public class AttractionController {

    private final IAttractionService attractionService;
    private final ICategoryService categoryService;

    @GetMapping("/page")
    public Result<PageDTO<AttractionVO>> page(PageQuery pageQuery,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String city,
                                              @RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) String level) {
        return Result.ok(attractionService.pageAttractions(pageQuery, keyword, city, categoryId, level));
    }

    @GetMapping("/{id}")
    public Result<AttractionVO> detail(@PathVariable("id") Long id) {
        return Result.ok(attractionService.getDetail(id));
    }

    @GetMapping("/categories")
    public Result<List<CategoryVO>> categories() {
        return Result.ok(categoryService.listEnabled());
    }
}
