package com.jx.hotel.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.exception.BadRequestException;
import com.jx.common.exception.BizIllegalException;
import com.jx.common.utils.BeanUtils;
import com.jx.hotel.domain.dto.RoomTypeFormDTO;
import com.jx.hotel.domain.po.Hotel;
import com.jx.hotel.domain.po.RoomInventory;
import com.jx.hotel.domain.po.RoomType;
import com.jx.hotel.domain.vo.RoomTypeVO;
import com.jx.hotel.mapper.HotelMapper;
import com.jx.hotel.mapper.RoomInventoryMapper;
import com.jx.hotel.mapper.RoomTypeMapper;
import com.jx.hotel.service.IRoomTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RoomTypeServiceImpl extends ServiceImpl<RoomTypeMapper, RoomType> implements IRoomTypeService {

    private final HotelMapper hotelMapper;
    private final RoomInventoryMapper roomInventoryMapper;

    @Override
    public List<RoomTypeVO> listByHotel(Long hotelId) {
        List<RoomType> list = list(Wrappers.<RoomType>lambdaQuery()
                .eq(RoomType::getHotelId, hotelId)
                .eq(RoomType::getStatus, 1)
                .orderByAsc(RoomType::getPrice));
        return BeanUtils.copyList(list, RoomTypeVO.class);
    }

    @Override
    public void add(Long hotelId, RoomTypeFormDTO dto) {
        Long exists = hotelMapper.selectCount(Wrappers.<Hotel>lambdaQuery().eq(Hotel::getId, hotelId));
        if (exists == 0) {
            throw new BadRequestException("酒店不存在");
        }
        RoomType roomType = BeanUtils.copyBean(dto, RoomType.class);
        roomType.setHotelId(hotelId);
        roomType.setStatus(1);
        save(roomType);
    }

    @Override
    public void update(Long roomTypeId, RoomTypeFormDTO dto) {
        RoomType roomType = getById(roomTypeId);
        if (roomType == null) {
            throw new BadRequestException("房型不存在");
        }
        roomType.setName(dto.getName());
        roomType.setBedType(dto.getBedType());
        roomType.setArea(dto.getArea());
        roomType.setCapacity(dto.getCapacity());
        roomType.setPrice(dto.getPrice());
        roomType.setBreakfast(dto.getBreakfast());
        roomType.setWindows(dto.getWindows());
        roomType.setStock(dto.getStock());
        updateById(roomType);
    }

    @Override
    public void updateStatus(Long roomTypeId, Integer status) {
        RoomType roomType = new RoomType();
        roomType.setId(roomTypeId);
        roomType.setStatus(status);
        updateById(roomType);
    }

    @Override
    @Transactional
    public void deductStock(Long roomTypeId, LocalDate businessDate, Integer quantity) {
        if (businessDate == null || businessDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("入住日期不合法");
        }
        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("数量不合法");
        }
        RoomType roomType = getById(roomTypeId);
        if (roomType == null || !Objects.equals(roomType.getStatus(), 1)) {
            throw new BizIllegalException("房型不存在或已停售");
        }
        // 初始化当日库存
        RoomInventory inventory = roomInventoryMapper.selectOne(Wrappers.<RoomInventory>lambdaQuery()
                .eq(RoomInventory::getRoomTypeId, roomTypeId)
                .eq(RoomInventory::getBusinessDate, businessDate));
        if (inventory == null) {
            roomInventoryMapper.initInventory(roomTypeId, businessDate, roomType.getStock());
        }
        int rows = roomInventoryMapper.deductStock(roomTypeId, businessDate, quantity);
        if (rows == 0) {
            throw new BizIllegalException("当日房源库存不足");
        }
    }

    @Override
    public void releaseStock(Long roomTypeId, LocalDate businessDate, Integer quantity) {
        if (quantity == null || quantity <= 0 || businessDate == null) {
            return;
        }
        roomInventoryMapper.releaseStock(roomTypeId, businessDate, quantity);
    }
}
