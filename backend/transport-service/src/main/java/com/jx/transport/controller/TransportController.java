package com.jx.transport.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.transport.domain.vo.TransportVO;
import com.jx.transport.service.ITransportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/transports")
@RequiredArgsConstructor
public class TransportController {

    private final ITransportService transportService;

    @GetMapping("/page")
    public Result<PageDTO<TransportVO>> page(PageQuery pageQuery,
                                             @RequestParam(required = false) Integer type,
                                             @RequestParam(required = false) String fromCity,
                                             @RequestParam(required = false) String toCity,
                                             @RequestParam(required = false)
                                             @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate departDate) {
        return Result.ok(transportService.pageTransports(pageQuery, type, fromCity, toCity, departDate));
    }

    @GetMapping("/{id}")
    public Result<TransportVO> detail(@PathVariable("id") Long id) {
        return Result.ok(transportService.getDetail(id));
    }
}
