package com.jx.hotel.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.common.utils.BeanUtils;
import com.jx.hotel.domain.dto.HotelFormDTO;
import com.jx.hotel.domain.dto.RoomTypeFormDTO;
import com.jx.hotel.domain.dto.StatusDTO;
import com.jx.hotel.domain.vo.HotelVO;
import com.jx.hotel.domain.vo.RoomTypeVO;
import com.jx.hotel.service.IHotelService;
import com.jx.hotel.service.IRoomTypeService;
import jakarta.validation.Valid;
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
 * 酒店后台管理（网关拦截 /api/admin/** 仅管理员可访问）
 */
@RestController
@RequestMapping("/admin/hotels")
@RequiredArgsConstructor
public class AdminHotelController {

    private final IHotelService hotelService;
    private final IRoomTypeService roomTypeService;

    @GetMapping
    public Result<PageDTO<HotelVO>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Integer status) {
        return Result.ok(hotelService.pageAdmin(pageQuery, keyword, status));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody HotelFormDTO dto) {
        hotelService.create(dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Long id, @Valid @RequestBody HotelFormDTO dto) {
        hotelService.update(id, dto);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusDTO dto) {
        hotelService.updateStatus(id, dto.getStatus());
        return Result.ok();
    }

    // ---------- 房型 ----------
    @GetMapping("/{id}/room-types")
    public Result<List<RoomTypeVO>> roomTypes(@PathVariable("id") Long id) {
        return Result.ok(roomTypeService.listByHotel(id));
    }

    @PostMapping("/{id}/room-types")
    public Result<Void> addRoomType(@PathVariable("id") Long id, @Valid @RequestBody RoomTypeFormDTO dto) {
        roomTypeService.add(id, dto);
        return Result.ok();
    }

    @PutMapping("/room-types/{roomTypeId}")
    public Result<Void> updateRoomType(@PathVariable("roomTypeId") Long roomTypeId,
                                       @Valid @RequestBody RoomTypeFormDTO dto) {
        roomTypeService.update(roomTypeId, dto);
        return Result.ok();
    }

    @PutMapping("/room-types/{roomTypeId}/status")
    public Result<Void> updateRoomTypeStatus(@PathVariable("roomTypeId") Long roomTypeId,
                                             @Valid @RequestBody StatusDTO dto) {
        roomTypeService.updateStatus(roomTypeId, dto.getStatus());
        return Result.ok();
    }

    @GetMapping("/room-types/{roomTypeId}")
    public Result<RoomTypeVO> roomTypeDetail(@PathVariable("roomTypeId") Long roomTypeId) {
        return Result.ok(BeanUtils.copyBean(roomTypeService.getById(roomTypeId), RoomTypeVO.class));
    }
}
