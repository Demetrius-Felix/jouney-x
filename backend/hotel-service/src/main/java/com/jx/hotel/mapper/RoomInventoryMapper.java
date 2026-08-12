package com.jx.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.hotel.domain.po.RoomInventory;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;

@Mapper
public interface RoomInventoryMapper extends BaseMapper<RoomInventory> {

    /** 初始化当日库存(已存在则不修改) */
    @Insert("INSERT INTO hotel_room_inventory (room_type_id, business_date, stock, booked) " +
            "VALUES (#{roomTypeId}, #{businessDate}, #{stock}, 0) " +
            "ON DUPLICATE KEY UPDATE room_type_id = room_type_id")
    int initInventory(@Param("roomTypeId") Long roomTypeId,
                      @Param("businessDate") LocalDate businessDate,
                      @Param("stock") Integer stock);

    /** 乐观扣减当日房态库存 */
    @Update("UPDATE hotel_room_inventory SET booked = booked + #{quantity}, stock = stock - #{quantity} " +
            "WHERE room_type_id = #{roomTypeId} AND business_date = #{businessDate} AND stock >= #{quantity}")
    int deductStock(@Param("roomTypeId") Long roomTypeId,
                    @Param("businessDate") LocalDate businessDate,
                    @Param("quantity") Integer quantity);

    /** 释放当日房态库存 */
    @Update("UPDATE hotel_room_inventory SET stock = stock + #{quantity}, booked = GREATEST(booked - #{quantity}, 0) " +
            "WHERE room_type_id = #{roomTypeId} AND business_date = #{businessDate}")
    int releaseStock(@Param("roomTypeId") Long roomTypeId,
                     @Param("businessDate") LocalDate businessDate,
                     @Param("quantity") Integer quantity);
}
