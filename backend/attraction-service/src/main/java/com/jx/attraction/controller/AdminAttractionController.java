package com.jx.attraction.controller;

import com.jx.attraction.domain.dto.AttractionFormDTO;
import com.jx.attraction.domain.dto.CategoryFormDTO;
import com.jx.attraction.domain.dto.SkuFormDTO;
import com.jx.attraction.domain.dto.StatusDTO;
import com.jx.attraction.domain.vo.AttractionVO;
import com.jx.attraction.domain.vo.CategoryVO;
import com.jx.attraction.domain.vo.SkuVO;
import com.jx.attraction.service.IAttractionService;
import com.jx.attraction.service.ICategoryService;
import com.jx.attraction.service.ISkuService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 景点后台管理（网关拦截 /api/admin/** 仅管理员可访问）
 */
@RestController
@RequestMapping("/admin/attractions")
@RequiredArgsConstructor
public class AdminAttractionController {

    private final IAttractionService attractionService;
    private final ISkuService skuService;
    private final ICategoryService categoryService;

    // ---------- 景点 ----------
    @GetMapping
    public Result<PageDTO<AttractionVO>> page(PageQuery pageQuery,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Integer status) {
        return Result.ok(attractionService.pageAdmin(pageQuery, keyword, status));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody AttractionFormDTO dto) {
        attractionService.create(dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Long id, @Valid @RequestBody AttractionFormDTO dto) {
        attractionService.update(id, dto);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusDTO dto) {
        attractionService.updateStatus(id, dto.getStatus());
        return Result.ok();
    }

    // ---------- 门票SKU ----------
    @PostMapping("/{id}/skus")
    public Result<Void> addSku(@PathVariable("id") Long id, @Valid @RequestBody SkuFormDTO dto) {
        skuService.add(id, dto);
        return Result.ok();
    }

    @PutMapping("/skus/{skuId}")
    public Result<Void> updateSku(@PathVariable("skuId") Long skuId, @Valid @RequestBody SkuFormDTO dto) {
        skuService.update(skuId, dto);
        return Result.ok();
    }

    @PutMapping("/skus/{skuId}/status")
    public Result<Void> updateSkuStatus(@PathVariable("skuId") Long skuId, @Valid @RequestBody StatusDTO dto) {
        skuService.updateStatus(skuId, dto.getStatus());
        return Result.ok();
    }

    @GetMapping("/skus/{skuId}")
    public Result<SkuVO> skuDetail(@PathVariable("skuId") Long skuId) {
        return Result.ok(com.jx.common.utils.BeanUtils.copyBean(skuService.getById(skuId), SkuVO.class));
    }

    // ---------- 分类 ----------
    @GetMapping("/categories")
    public Result<List<CategoryVO>> categories() {
        return Result.ok(categoryService.listEnabled());
    }

    @PostMapping("/categories")
    public Result<Void> createCategory(@Valid @RequestBody CategoryFormDTO dto) {
        categoryService.create(dto);
        return Result.ok();
    }

    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable("id") Long id, @Valid @RequestBody CategoryFormDTO dto) {
        categoryService.update(id, dto);
        return Result.ok();
    }

    @PutMapping("/categories/{id}/status")
    public Result<Void> updateCategoryStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusDTO dto) {
        categoryService.updateStatus(id, dto.getStatus());
        return Result.ok();
    }
}
