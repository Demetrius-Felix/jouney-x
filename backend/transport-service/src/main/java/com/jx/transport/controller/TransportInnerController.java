package com.jx.transport.controller;

import com.jx.api.dto.SeatDTO;
import com.jx.api.dto.TransportDTO;
import com.jx.common.domain.Result;
import com.jx.common.utils.BeanUtils;
import com.jx.transport.domain.po.Transport;
import com.jx.transport.domain.po.TransportSeat;
import com.jx.transport.service.ISeatService;
import com.jx.transport.service.ITransportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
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
public class TransportInnerController {

    private final ITransportService transportService;
    private final ISeatService seatService;

    @GetMapping("/transports/{id}")
    public Result<TransportDTO> getById(@PathVariable("id") Long id) {
        Transport transport = transportService.getById(id);
        if (transport == null) {
            return Result.error(404, "班次不存在");
        }
        return Result.ok(toDTO(transport));
    }

    @GetMapping("/transports/list-all")
    public Result<List<TransportDTO>> listAll() {
        List<Transport> list = transportService.listOnShelf();
        return Result.ok(list.stream().map(this::toDTO).toList());
    }

    @GetMapping("/seats/{id}")
    public Result<SeatDTO> getSeatById(@PathVariable("id") Long id) {
        TransportSeat seat = seatService.getById(id);
        if (seat == null) {
            return Result.error(404, "舱位不存在");
        }
        return Result.ok(BeanUtils.copyBean(seat, SeatDTO.class));
    }

    @PutMapping("/seats/{id}/deduct")
    public Result<Void> deductStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity) {
        seatService.deductStock(id, quantity);
        return Result.ok();
    }

    @PutMapping("/seats/{id}/release")
    public Result<Void> releaseStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity) {
        seatService.releaseStock(id, quantity);
        return Result.ok();
    }

    private TransportDTO toDTO(Transport transport) {
        TransportDTO dto = BeanUtils.copyBean(transport, TransportDTO.class);
        List<TransportSeat> seats = seatService.lambdaQuery()
                .eq(TransportSeat::getTransportId, transport.getId())
                .eq(TransportSeat::getStatus, 1)
                .list();
        dto.setSeats(seats.stream().map(s -> BeanUtils.copyBean(s, SeatDTO.class)).toList());
        return dto;
    }
}
