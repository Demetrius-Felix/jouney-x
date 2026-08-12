package com.jx.api.client;

import com.jx.api.config.DefaultFeignConfig;
import com.jx.api.dto.SeatDTO;
import com.jx.api.dto.TransportDTO;
import com.jx.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "transport-service", configuration = DefaultFeignConfig.class)
public interface TransportClient {

    @GetMapping("/inner/transports/{id}")
    Result<TransportDTO> getById(@PathVariable("id") Long id);

    /** 全部在售班次（含座位，用于搜索索引同步） */
    @GetMapping("/inner/transports/list-all")
    Result<List<TransportDTO>> listAll();

    @GetMapping("/inner/seats/{id}")
    Result<SeatDTO> getSeatById(@PathVariable("id") Long id);

    /** 扣减座位库存 */
    @PutMapping("/inner/seats/{id}/deduct")
    Result<Void> deductStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);

    /** 释放座位库存 */
    @PutMapping("/inner/seats/{id}/release")
    Result<Void> releaseStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);
}
