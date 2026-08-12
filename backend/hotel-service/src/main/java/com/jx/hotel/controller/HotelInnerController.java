package com.jx.hotel.controller;

import com.jx.api.dto.HotelDTO;
import com.jx.api.dto.RoomTypeDTO;
import com.jx.api.dto.StatsDTO;
import com.jx.common.domain.Result;
import com.jx.common.utils.BeanUtils;
import com.jx.hotel.domain.po.Hotel;
import com.jx.hotel.domain.po.RoomType;
import com.jx.hotel.service.IHotelService;
import com.jx.hotel.service.IRoomTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 内部接口：仅允许其他服务通过 Feign 调用（不走网关）
 */
@RestController
@RequestMapping("/inner")
@RequiredArgsConstructor
public class HotelInnerController {

    private final IHotelService hotelService;
    private final IRoomTypeService roomTypeService;

    @GetMapping("/hotels/{id}")
    public Result<HotelDTO> getById(@PathVariable("id") Long id) {
        Hotel hotel = hotelService.getById(id);
        if (hotel == null) {
            return Result.error(404, "酒店不存在");
        }
        return Result.ok(toDTO(hotel));
    }

    @GetMapping("/hotels/list-all")
    public Result<List<HotelDTO>> listAll() {
        List<Hotel> list = hotelService.lambdaQuery().eq(Hotel::getStatus, 1).list();
        return Result.ok(list.stream().map(this::toDTO).toList());
    }

    @GetMapping("/room-types/{id}")
    public Result<RoomTypeDTO> getRoomTypeById(@PathVariable("id") Long id) {
        RoomType roomType = roomTypeService.getById(id);
        if (roomType == null) {
            return Result.error(404, "房型不存在");
        }
        return Result.ok(BeanUtils.copyBean(roomType, RoomTypeDTO.class));
    }

    @PutMapping("/room-types/{id}/deduct")
    public Result<Void> deductStock(@PathVariable("id") Long id,
                                    @RequestParam("businessDate") String businessDate,
                                    @RequestParam("quantity") Integer quantity) {
        roomTypeService.deductStock(id, LocalDate.parse(businessDate), quantity);
        return Result.ok();
    }

    @PutMapping("/room-types/{id}/release")
    public Result<Void> releaseStock(@PathVariable("id") Long id,
                                     @RequestParam("businessDate") String businessDate,
                                     @RequestParam("quantity") Integer quantity) {
        roomTypeService.releaseStock(id, LocalDate.parse(businessDate), quantity);
        return Result.ok();
    }

    @PostMapping("/hotels/{id}/stats")
    public Result<Void> updateStats(@PathVariable("id") Long id, @RequestBody StatsDTO stats) {
        hotelService.updateStats(id, stats);
        return Result.ok();
    }

    private HotelDTO toDTO(Hotel hotel) {
        HotelDTO dto = BeanUtils.copyBean(hotel, HotelDTO.class);
        List<RoomType> roomTypes = roomTypeService.lambdaQuery()
                .eq(RoomType::getHotelId, hotel.getId())
                .eq(RoomType::getStatus, 1)
                .list();
        dto.setRoomTypes(roomTypes.stream().map(r -> BeanUtils.copyBean(r, RoomTypeDTO.class)).toList());
        return dto;
    }
}
