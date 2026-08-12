package com.jx.itinerary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.itinerary.domain.dto.ItemCreateDTO;
import com.jx.itinerary.domain.po.ItineraryItem;
import com.jx.itinerary.domain.vo.ItemVO;

import java.util.List;

public interface IItemService extends IService<ItineraryItem> {

    List<ItemVO> listByItinerary(Long itineraryId);

    void add(Long itineraryId, ItemCreateDTO dto);

    void update(Long itemId, ItemCreateDTO dto);

    void remove(Long itemId);
}
