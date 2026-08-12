package com.jx.transport.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.common.utils.BeanUtils;
import com.jx.transport.domain.dto.SeatFormDTO;
import com.jx.transport.domain.dto.StatusDTO;
import com.jx.transport.domain.dto.TransportFormDTO;
import com.jx.transport.domain.vo.SeatVO;
import com.jx.transport.domain.vo.TransportVO;
import com.jx.transport.service.ISeatService;
import com.jx.transport.service.ITransportService;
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
 * 交通后台管理（网关拦截 /api/admin/** 仅管理员可访问）
 */
@RestController
@RequestMapping("/admin/transports")
@RequiredArgsConstructor
public class AdminTransportController {

    private final ITransportService transportService;
    private final ISeatService seatService;

    @GetMapping
    public Result<PageDTO<TransportVO>> page(PageQuery pageQuery,
                                             @RequestParam(required = false) Integer type,
                                             @RequestParam(required = false) Integer status) {
        return Result.ok(transportService.pageAdmin(pageQuery, type, status));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody TransportFormDTO dto) {
        transportService.create(dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Long id, @Valid @RequestBody TransportFormDTO dto) {
        transportService.update(id, dto);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusDTO dto) {
        transportService.updateStatus(id, dto.getStatus());
        return Result.ok();
    }

    // ---------- 舱位/座位 ----------
    @GetMapping("/{id}/seats")
    public Result<List<SeatVO>> seats(@PathVariable("id") Long id) {
        return Result.ok(seatService.listByTransport(id));
    }

    @PostMapping("/{id}/seats")
    public Result<Void> addSeat(@PathVariable("id") Long id, @Valid @RequestBody SeatFormDTO dto) {
        seatService.add(id, dto);
        return Result.ok();
    }

    @PutMapping("/seats/{seatId}")
    public Result<Void> updateSeat(@PathVariable("seatId") Long seatId, @Valid @RequestBody SeatFormDTO dto) {
        seatService.update(seatId, dto);
        return Result.ok();
    }

    @PutMapping("/seats/{seatId}/status")
    public Result<Void> updateSeatStatus(@PathVariable("seatId") Long seatId, @Valid @RequestBody StatusDTO dto) {
        seatService.updateStatus(seatId, dto.getStatus());
        return Result.ok();
    }

    @GetMapping("/seats/{seatId}")
    public Result<SeatVO> seatDetail(@PathVariable("seatId") Long seatId) {
        return Result.ok(BeanUtils.copyBean(seatService.getById(seatId), SeatVO.class));
    }
}
