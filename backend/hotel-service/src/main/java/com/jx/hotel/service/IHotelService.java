package com.jx.hotel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.api.dto.StatsDTO;
import com.jx.hotel.domain.dto.HotelFormDTO;
import com.jx.hotel.domain.po.Hotel;
import com.jx.hotel.domain.vo.HotelVO;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;

import java.util.List;

public interface IHotelService extends IService<Hotel> {

    /** 前台分页查询(仅营业) */
    PageDTO<HotelVO> pageHotels(PageQuery pageQuery, String keyword, String city, Integer starLevel);

    /** 前台详情(含房型与最低价) */
    HotelVO getDetail(Long id);

    /** 可预订城市列表 */
    List<String> listCities();

    /** 管理员分页查询 */
    PageDTO<HotelVO> pageAdmin(PageQuery pageQuery, String keyword, Integer status);

    void create(HotelFormDTO dto);

    void update(Long id, HotelFormDTO dto);

    void updateStatus(Long id, Integer status);

    /** 评价统计增量更新 */
    void updateStats(Long id, StatsDTO stats);
}
