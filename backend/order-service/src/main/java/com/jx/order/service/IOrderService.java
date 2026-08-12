package com.jx.order.service;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.order.domain.dto.OrderCreateDTO;
import com.jx.order.domain.vo.OrderVO;

public interface IOrderService {

    /** 创建订单(扣减供应方库存) */
    OrderVO create(OrderCreateDTO dto);

    /** 我的订单分页 */
    PageDTO<OrderVO> pageMine(PageQuery pageQuery, Integer status);

    /** 订单详情 */
    OrderVO getDetail(Long id);

    /** 支付(模拟支付网关) */
    void pay(Long id);

    /** 取消订单(释放库存) */
    void cancel(Long id);

    /** 退款(释放库存) */
    void refund(Long id);

    /** 管理员分页查询 */
    PageDTO<OrderVO> pageAdmin(PageQuery pageQuery, Long userId, Integer type, Integer status);

    /** 定时任务:关闭超时未支付订单 */
    void closeExpiredUnpaid();

    /** 定时任务:完成已过期的支付订单 */
    void finishExpiredPaid();
}
