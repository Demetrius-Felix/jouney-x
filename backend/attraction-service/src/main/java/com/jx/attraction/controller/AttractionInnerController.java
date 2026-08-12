package com.jx.attraction.controller;

import com.jx.api.dto.AttractionDTO;
import com.jx.api.dto.SkuDTO;
import com.jx.api.dto.StatsDTO;
import com.jx.attraction.domain.po.Attraction;
import com.jx.attraction.domain.po.AttractionSku;
import com.jx.attraction.service.IAttractionService;
import com.jx.attraction.service.ISkuService;
import com.jx.common.domain.Result;
import com.jx.common.utils.BeanUtils;
import lombok.RequiredArgsConstructor;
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
 * 内部接口：仅允许其他服务通过 Feign 调用（不走网关）
 */
@RestController
@RequestMapping("/inner")
@RequiredArgsConstructor
public class AttractionInnerController {

    private final IAttractionService attractionService;
    private final ISkuService skuService;

    @GetMapping("/attractions/{id}")
    public Result<AttractionDTO> getById(@PathVariable("id") Long id) {
        Attraction attraction = attractionService.getById(id);
        if (attraction == null) {
            return Result.error(404, "景点不存在");
        }
        return Result.ok(toDTO(attraction));
    }

    @GetMapping("/attractions/list-all")
    public Result<List<AttractionDTO>> listAll() {
        List<Attraction> list = attractionService.lambdaQuery()
                .eq(Attraction::getStatus, 1).list();
        return Result.ok(list.stream().map(this::toDTO).toList());
    }

    @GetMapping("/skus/{id}")
    public Result<SkuDTO> getSkuById(@PathVariable("id") Long id) {
        AttractionSku sku = skuService.getById(id);
        if (sku == null) {
            return Result.error(404, "门票不存在");
        }
        return Result.ok(BeanUtils.copyBean(sku, SkuDTO.class));
    }

    @PutMapping("/skus/{id}/deduct")
    public Result<Void> deductStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity) {
        skuService.deductStock(id, quantity);
        return Result.ok();
    }

    @PutMapping("/skus/{id}/release")
    public Result<Void> releaseStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity) {
        skuService.releaseStock(id, quantity);
        return Result.ok();
    }

    @PostMapping("/attractions/{id}/stats")
    public Result<Void> updateStats(@PathVariable("id") Long id, @RequestBody StatsDTO stats) {
        attractionService.updateStats(id, stats);
        return Result.ok();
    }

    private AttractionDTO toDTO(Attraction attraction) {
        AttractionDTO dto = BeanUtils.copyBean(attraction, AttractionDTO.class);
        List<AttractionSku> skus = skuService.lambdaQuery()
                .eq(AttractionSku::getAttractionId, attraction.getId())
                .eq(AttractionSku::getStatus, 1)
                .list();
        dto.setSkus(skus.stream().map(s -> BeanUtils.copyBean(s, SkuDTO.class)).toList());
        return dto;
    }
}
