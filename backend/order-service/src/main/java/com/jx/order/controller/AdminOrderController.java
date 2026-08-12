package com.jx.order.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.order.domain.vo.OrderVO;
import com.jx.order.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单后台管理（网关拦截 /api/admin/** 仅管理员可访问）
 */
@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final IOrderService orderService;

    @GetMapping
    public Result<PageDTO<OrderVO>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) Long userId,
                                         @RequestParam(required = false) Integer type,
                                         @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.pageAdmin(pageQuery, userId, type, status));
    }
}
