package com.jx.itinerary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.itinerary.domain.dto.ItineraryCreateDTO;
import com.jx.itinerary.domain.dto.ItineraryUpdateDTO;
import com.jx.itinerary.domain.po.Itinerary;
import com.jx.itinerary.domain.vo.ItineraryVO;

public interface IItineraryService extends IService<Itinerary> {

    /** 我的行程分页 */
    PageDTO<ItineraryVO> pageMine(PageQuery pageQuery, Integer status);

    /** 公开行程分页 */
    PageDTO<ItineraryVO> pageShared(PageQuery pageQuery);

    /** 详情(含行程项) */
    ItineraryVO getDetail(Long id);

    ItineraryVO create(ItineraryCreateDTO dto);

    void update(Long id, ItineraryUpdateDTO dto);

    void remove(Long id);

    /** 发布 */
    void publish(Long id);

    /** 校验归属并返回 */
    Itinerary getOwned(Long id);
}
