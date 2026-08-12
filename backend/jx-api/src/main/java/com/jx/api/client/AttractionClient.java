package com.jx.api.client;

import com.jx.api.config.DefaultFeignConfig;
import com.jx.api.dto.AttractionDTO;
import com.jx.api.dto.SkuDTO;
import com.jx.api.dto.StatsDTO;
import com.jx.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "attraction-service", configuration = DefaultFeignConfig.class)
public interface AttractionClient {

    @GetMapping("/inner/attractions/{id}")
    Result<AttractionDTO> getById(@PathVariable("id") Long id);

    /** 全部在售景点（含SKU，用于搜索索引同步） */
    @GetMapping("/inner/attractions/list-all")
    Result<List<AttractionDTO>> listAll();

    @GetMapping("/inner/skus/{id}")
    Result<SkuDTO> getSkuById(@PathVariable("id") Long id);

    /** 扣减门票库存 */
    @PutMapping("/inner/skus/{id}/deduct")
    Result<Void> deductStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);

    /** 释放门票库存（取消/退款/下单失败补偿） */
    @PutMapping("/inner/skus/{id}/release")
    Result<Void> releaseStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);

    /** 更新评价统计 */
    @PostMapping("/inner/attractions/{id}/stats")
    Result<Void> updateStats(@PathVariable("id") Long id, @RequestBody StatsDTO stats);
}
