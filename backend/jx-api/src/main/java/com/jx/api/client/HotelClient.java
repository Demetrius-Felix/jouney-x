package com.jx.api.client;

import com.jx.api.config.DefaultFeignConfig;
import com.jx.api.dto.HotelDTO;
import com.jx.api.dto.RoomTypeDTO;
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

@FeignClient(name = "hotel-service", configuration = DefaultFeignConfig.class)
public interface HotelClient {

    @GetMapping("/inner/hotels/{id}")
    Result<HotelDTO> getById(@PathVariable("id") Long id);

    /** 全部在售酒店（含房型，用于搜索索引同步） */
    @GetMapping("/inner/hotels/list-all")
    Result<List<HotelDTO>> listAll();

    @GetMapping("/inner/room-types/{id}")
    Result<RoomTypeDTO> getRoomTypeById(@PathVariable("id") Long id);

    /** 扣减指定日期的房态库存 */
    @PutMapping("/inner/room-types/{id}/deduct")
    Result<Void> deductStock(@PathVariable("id") Long id,
                             @RequestParam("businessDate") String businessDate,
                             @RequestParam("quantity") Integer quantity);

    /** 释放指定日期的房态库存 */
    @PutMapping("/inner/room-types/{id}/release")
    Result<Void> releaseStock(@PathVariable("id") Long id,
                              @RequestParam("businessDate") String businessDate,
                              @RequestParam("quantity") Integer quantity);

    /** 更新评价统计 */
    @PostMapping("/inner/hotels/{id}/stats")
    Result<Void> updateStats(@PathVariable("id") Long id, @RequestBody StatsDTO stats);
}
