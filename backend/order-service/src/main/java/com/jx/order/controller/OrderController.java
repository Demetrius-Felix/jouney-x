package com.jx.order.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.order.domain.dto.OrderCreateDTO;
import com.jx.order.domain.vo.OrderVO;
import com.jx.order.service.IOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final IOrderService orderService;

    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok(orderService.create(dto));
    }

    @GetMapping("/page")
    public Result<PageDTO<OrderVO>> pageMine(PageQuery pageQuery,
                                             @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.pageMine(pageQuery, status));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable("id") Long id) {
        return Result.ok(orderService.getDetail(id));
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable("id") Long id) {
        orderService.pay(id);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable("id") Long id) {
        orderService.cancel(id);
        return Result.ok();
    }

    @PostMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable("id") Long id) {
        orderService.refund(id);
        return Result.ok();
    }
}
