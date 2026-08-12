package com.jx.order.task;

import com.jx.order.service.IOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单状态定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCloseTask {

    private final IOrderService orderService;

    /** 每分钟扫描并关闭超时未支付订单 */
    @Scheduled(fixedDelay = 60_000, initialDelay = 60_000)
    public void closeUnpaidOrders() {
        orderService.closeExpiredUnpaid();
    }

    /** 每天凌晨2点完成已过期的支付订单 */
    @Scheduled(cron = "0 0 2 * * ?")
    public void finishPaidOrders() {
        orderService.finishExpiredPaid();
    }
}
