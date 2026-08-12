package com.jx.order.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jx.api.client.AttractionClient;
import com.jx.api.client.HotelClient;
import com.jx.api.client.TransportClient;
import com.jx.api.dto.AttractionDTO;
import com.jx.api.dto.HotelDTO;
import com.jx.api.dto.RoomTypeDTO;
import com.jx.api.dto.SeatDTO;
import com.jx.api.dto.SkuDTO;
import com.jx.api.dto.TransportDTO;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.common.exception.BadRequestException;
import com.jx.common.exception.BizIllegalException;
import com.jx.common.exception.CommonException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.order.domain.dto.OrderCreateDTO;
import com.jx.order.domain.enums.OrderStatus;
import com.jx.order.domain.enums.OrderType;
import com.jx.order.domain.po.Order;
import com.jx.order.domain.po.OrderDetail;
import com.jx.order.domain.vo.OrderVO;
import com.jx.order.mapper.OrderDetailMapper;
import com.jx.order.mapper.OrderMapper;
import com.jx.order.service.IOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    /** 支付超时时间(分钟) */
    private static final int PAY_EXPIRE_MINUTES = 30;
    /** 支付后完成订单天数 */
    private static final int FINISH_AFTER_DAYS = 7;

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final AttractionClient attractionClient;
    private final HotelClient hotelClient;
    private final TransportClient transportClient;

    @Override
    @Transactional
    public OrderVO create(OrderCreateDTO dto) {
        OrderType type = OrderType.fromCode(dto.getType());
        Order order = new Order();
        order.setOrderNo(generateOrderNo(type));
        order.setUserId(UserContext.getUserId());
        order.setType(type.getCode());
        order.setSupplierId(dto.getSupplierId());
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setRemark(dto.getRemark());
        order.setStatus(OrderStatus.UNPAID.getCode());
        order.setTotalAmount(BigDecimal.ZERO);
        order.setPayAmount(BigDecimal.ZERO);

        List<OrderDetail> details = new ArrayList<>();
        // 已扣减库存的补偿动作(下单失败时回滚库存)
        List<Runnable> compensations = new ArrayList<>();
        try {
            for (OrderCreateDTO.OrderItemDTO item : dto.getItems()) {
                switch (type) {
                    case ATTRACTION -> {
                        SkuDTO sku = requireData(attractionClient.getSkuById(item.getSkuId()), "门票不存在");
                        AttractionDTO attraction = requireData(attractionClient.getById(sku.getAttractionId()), "景点不存在");
                        order.setSupplierName(attraction.getName());
                        order.setTitle(attraction.getName() + "-" + sku.getName());
                        attractionClient.deductStock(sku.getId(), item.getQuantity());
                        compensations.add(() -> attractionClient.releaseStock(sku.getId(), item.getQuantity()));
                        details.add(buildDetail(order, sku.getId(), sku.getName(), sku.getPrice(), item));
                    }
                    case HOTEL -> {
                        if (item.getUseDate() == null) {
                            throw new BadRequestException("酒店订单必须指定入住日期");
                        }
                        RoomTypeDTO roomType = requireData(hotelClient.getRoomTypeById(item.getSkuId()), "房型不存在");
                        HotelDTO hotel = requireData(hotelClient.getById(roomType.getHotelId()), "酒店不存在");
                        order.setSupplierName(hotel.getName());
                        order.setTitle(hotel.getName() + "-" + roomType.getName());
                        hotelClient.deductStock(roomType.getId(), item.getUseDate().toString(), item.getQuantity());
                        compensations.add(() -> hotelClient.releaseStock(roomType.getId(), item.getUseDate().toString(), item.getQuantity()));
                        details.add(buildDetail(order, roomType.getId(), roomType.getName(), roomType.getPrice(), item));
                    }
                    case TRANSPORT -> {
                        SeatDTO seat = requireData(transportClient.getSeatById(item.getSkuId()), "舱位不存在");
                        TransportDTO transport = requireData(transportClient.getById(seat.getTransportId()), "班次不存在");
                        order.setSupplierName(transport.getCode() + " " + transport.getFromCity() + "→" + transport.getToCity());
                        order.setTitle(transport.getCode() + " " + transport.getFromCity() + "→" + transport.getToCity() + "-" + seat.getSeatType());
                        transportClient.deductStock(seat.getId(), item.getQuantity());
                        compensations.add(() -> transportClient.releaseStock(seat.getId(), item.getQuantity()));
                        details.add(buildDetail(order, seat.getId(), seat.getSeatType(), seat.getPrice(), item));
                    }
                    default -> throw new BadRequestException("非法的订单类型");
                }
            }
            // 本地落库
            order.setTotalAmount(details.stream().map(OrderDetail::getSubTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
            order.setPayAmount(order.getTotalAmount());
            orderMapper.insert(order);
            details.forEach(d -> d.setOrderId(order.getId()));
            details.forEach(orderDetailMapper::insert);
        } catch (Exception e) {
            // 补偿已扣减的库存
            compensations.forEach(this::safeRun);
            if (e instanceof CommonException commonException) {
                throw commonException;
            }
            log.error("创建订单失败", e);
            throw new BizIllegalException("下单失败，请稍后重试");
        }
        return buildVO(order, details);
    }

    @Override
    public PageDTO<OrderVO> pageMine(PageQuery pageQuery, Integer status) {
        var wrapper = Wrappers.<Order>lambdaQuery()
                .eq(Order::getUserId, UserContext.getUserId())
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> page = orderMapper.selectPage(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public OrderVO getDetail(Long id) {
        Order order = getOwned(id);
        return buildVO(order, listDetails(order.getId()));
    }

    @Override
    @Transactional
    public void pay(Long id) {
        Order order = getOwned(id);
        if (!Objects.equals(order.getStatus(), OrderStatus.UNPAID.getCode())) {
            throw new BizIllegalException("订单状态不支持支付");
        }
        if (order.getCreateTime().plusMinutes(PAY_EXPIRE_MINUTES).isBefore(LocalDateTime.now())) {
            closeAndRelease(order);
            throw new BizIllegalException("订单已超时关闭，请重新下单");
        }
        // TODO 生产环境：接入支付服务(pay-service/微信/支付宝)完成真实扣款
        order.setStatus(OrderStatus.PAID.getCode());
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        Order order = getOwned(id);
        if (!Objects.equals(order.getStatus(), OrderStatus.UNPAID.getCode())) {
            throw new BizIllegalException("仅待支付订单可取消");
        }
        closeAndRelease(order);
    }

    @Override
    @Transactional
    public void refund(Long id) {
        Order order = getOwned(id);
        if (!Objects.equals(order.getStatus(), OrderStatus.PAID.getCode())) {
            throw new BizIllegalException("仅已支付订单可退款");
        }
        releaseStock(order);
        order.setStatus(OrderStatus.REFUNDED.getCode());
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    public PageDTO<OrderVO> pageAdmin(PageQuery pageQuery, Long userId, Integer type, Integer status) {
        var wrapper = Wrappers.<Order>lambdaQuery()
                .eq(userId != null, Order::getUserId, userId)
                .eq(type != null, Order::getType, type)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> page = orderMapper.selectPage(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    @Transactional
    public void closeExpiredUnpaid() {
        List<Order> expired = orderMapper.selectList(Wrappers.<Order>lambdaQuery()
                .eq(Order::getStatus, OrderStatus.UNPAID.getCode())
                .lt(Order::getCreateTime, LocalDateTime.now().minusMinutes(PAY_EXPIRE_MINUTES)));
        for (Order order : expired) {
            try {
                closeAndRelease(order);
            } catch (Exception e) {
                log.error("关闭超时订单失败, orderId={}", order.getId(), e);
            }
        }
    }

    @Override
    @Transactional
    public void finishExpiredPaid() {
        List<Order> finished = orderMapper.selectList(Wrappers.<Order>lambdaQuery()
                .eq(Order::getStatus, OrderStatus.PAID.getCode())
                .lt(Order::getPayTime, LocalDateTime.now().minusDays(FINISH_AFTER_DAYS)));
        for (Order order : finished) {
            order.setStatus(OrderStatus.FINISHED.getCode());
            order.setFinishTime(LocalDateTime.now());
            orderMapper.updateById(order);
        }
    }

    // ---------- 私有方法 ----------

    private OrderDetail buildDetail(Order order, Long skuId, String skuName, BigDecimal skuPrice,
                                    OrderCreateDTO.OrderItemDTO item) {
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(order.getId());
        detail.setSkuId(skuId);
        detail.setSkuName(skuName);
        detail.setSkuPrice(skuPrice);
        detail.setQuantity(item.getQuantity());
        detail.setSubTotal(skuPrice.multiply(BigDecimal.valueOf(item.getQuantity())));
        detail.setUseDate(item.getUseDate());
        return detail;
    }

    private <T> T requireData(Result<T> result, String message) {
        if (result == null || !result.success() || result.getData() == null) {
            throw new BizIllegalException(message);
        }
        return result.getData();
    }

    private void closeAndRelease(Order order) {
        releaseStock(order);
        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /** 释放订单占用的库存(尽力而为) */
    private void releaseStock(Order order) {
        List<OrderDetail> details = listDetails(order.getId());
        for (OrderDetail detail : details) {
            try {
                switch (OrderType.fromCode(order.getType())) {
                    case ATTRACTION -> attractionClient.releaseStock(detail.getSkuId(), detail.getQuantity());
                    case HOTEL -> {
                        if (detail.getUseDate() != null) {
                            hotelClient.releaseStock(detail.getSkuId(), detail.getUseDate().toString(), detail.getQuantity());
                        }
                    }
                    case TRANSPORT -> transportClient.releaseStock(detail.getSkuId(), detail.getQuantity());
                }
            } catch (Exception e) {
                log.error("释放库存失败, orderId={}, skuId={}", order.getId(), detail.getSkuId(), e);
            }
        }
    }

    private Order getOwned(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || !Objects.equals(order.getUserId(), UserContext.getUserId())) {
            throw new BadRequestException("订单不存在");
        }
        return order;
    }

    private List<OrderDetail> listDetails(Long orderId) {
        return orderDetailMapper.selectList(Wrappers.<OrderDetail>lambdaQuery()
                .eq(OrderDetail::getOrderId, orderId));
    }

    private PageDTO<OrderVO> toVOPage(Page<Order> page) {
        List<OrderVO> list = page.getRecords().stream().map(o -> buildVO(o, List.of())).toList();
        return PageDTO.of(list, page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    private OrderVO buildVO(Order order, List<OrderDetail> details) {
        OrderVO vo = BeanUtils.copyBean(order, OrderVO.class);
        vo.setTypeDesc(OrderType.fromCode(order.getType()).getDesc());
        vo.setStatusDesc(OrderStatus.fromCode(order.getStatus()).getDesc());
        vo.setDetails(BeanUtils.copyList(details, OrderVO.OrderDetailVO.class));
        return vo;
    }

    private void safeRun(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            log.warn("库存补偿失败", e);
        }
    }

    private String generateOrderNo(OrderType type) {
        String prefix = switch (type) {
            case ATTRACTION -> "A";
            case HOTEL -> "H";
            case TRANSPORT -> "T";
        };
        return prefix + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
