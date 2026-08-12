package com.jx.hotel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.hotel.domain.dto.RoomTypeFormDTO;
import com.jx.hotel.domain.po.RoomType;
import com.jx.hotel.domain.vo.RoomTypeVO;

import java.time.LocalDate;
import java.util.List;

public interface IRoomTypeService extends IService<RoomType> {

    List<RoomTypeVO> listByHotel(Long hotelId);

    void add(Long hotelId, RoomTypeFormDTO dto);

    void update(Long roomTypeId, RoomTypeFormDTO dto);

    void updateStatus(Long roomTypeId, Integer status);

    /** 扣减指定日期房态库存 */
    void deductStock(Long roomTypeId, LocalDate businessDate, Integer quantity);

    /** 释放指定日期房态库存 */
    void releaseStock(Long roomTypeId, LocalDate businessDate, Integer quantity);
}
