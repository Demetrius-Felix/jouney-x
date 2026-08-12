package com.jx.transport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.transport.domain.dto.SeatFormDTO;
import com.jx.transport.domain.po.TransportSeat;
import com.jx.transport.domain.vo.SeatVO;

import java.util.List;

public interface ISeatService extends IService<TransportSeat> {

    List<SeatVO> listByTransport(Long transportId);

    void add(Long transportId, SeatFormDTO dto);

    void update(Long seatId, SeatFormDTO dto);

    void updateStatus(Long seatId, Integer status);

    /** 扣减座位库存 */
    void deductStock(Long seatId, Integer quantity);

    /** 释放座位库存 */
    void releaseStock(Long seatId, Integer quantity);
}
