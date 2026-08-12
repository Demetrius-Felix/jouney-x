package com.jx.transport.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.exception.BadRequestException;
import com.jx.common.exception.BizIllegalException;
import com.jx.common.utils.BeanUtils;
import com.jx.transport.domain.dto.SeatFormDTO;
import com.jx.transport.domain.po.Transport;
import com.jx.transport.domain.po.TransportSeat;
import com.jx.transport.domain.vo.SeatVO;
import com.jx.transport.mapper.TransportMapper;
import com.jx.transport.mapper.TransportSeatMapper;
import com.jx.transport.service.ISeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl extends ServiceImpl<TransportSeatMapper, TransportSeat> implements ISeatService {

    private final TransportMapper transportMapper;

    @Override
    public List<SeatVO> listByTransport(Long transportId) {
        List<TransportSeat> list = list(Wrappers.<TransportSeat>lambdaQuery()
                .eq(TransportSeat::getTransportId, transportId)
                .eq(TransportSeat::getStatus, 1)
                .orderByAsc(TransportSeat::getPrice));
        return BeanUtils.copyList(list, SeatVO.class);
    }

    @Override
    public void add(Long transportId, SeatFormDTO dto) {
        Long exists = transportMapper.selectCount(
                Wrappers.<Transport>lambdaQuery().eq(Transport::getId, transportId));
        if (exists == 0) {
            throw new BadRequestException("班次不存在");
        }
        TransportSeat seat = BeanUtils.copyBean(dto, TransportSeat.class);
        seat.setTransportId(transportId);
        seat.setRemainStock(dto.getTotalStock());
        seat.setStatus(1);
        save(seat);
    }

    @Override
    public void update(Long seatId, SeatFormDTO dto) {
        TransportSeat seat = getById(seatId);
        if (seat == null) {
            throw new BadRequestException("舱位不存在");
        }
        seat.setSeatType(dto.getSeatType());
        seat.setPrice(dto.getPrice());
        int delta = dto.getTotalStock() - seat.getTotalStock();
        seat.setTotalStock(dto.getTotalStock());
        seat.setRemainStock(Math.max(seat.getRemainStock() + delta, 0));
        updateById(seat);
    }

    @Override
    public void updateStatus(Long seatId, Integer status) {
        TransportSeat seat = new TransportSeat();
        seat.setId(seatId);
        seat.setStatus(status);
        updateById(seat);
    }

    @Override
    public void deductStock(Long seatId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("数量不合法");
        }
        int rows = baseMapper.deductStock(seatId, quantity);
        if (rows == 0) {
            throw new BizIllegalException("该舱位余票不足");
        }
    }

    @Override
    public void releaseStock(Long seatId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            return;
        }
        baseMapper.releaseStock(seatId, quantity);
    }
}
