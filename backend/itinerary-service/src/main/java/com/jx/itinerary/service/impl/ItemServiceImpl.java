package com.jx.itinerary.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.itinerary.domain.dto.ItemCreateDTO;
import com.jx.itinerary.domain.po.Itinerary;
import com.jx.itinerary.domain.po.ItineraryItem;
import com.jx.itinerary.domain.vo.ItemVO;
import com.jx.itinerary.mapper.ItineraryItemMapper;
import com.jx.itinerary.mapper.ItineraryMapper;
import com.jx.itinerary.service.IItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl extends ServiceImpl<ItineraryItemMapper, ItineraryItem> implements IItemService {

    private final ItineraryMapper itineraryMapper;

    @Override
    public List<ItemVO> listByItinerary(Long itineraryId) {
        List<ItineraryItem> list = list(Wrappers.<ItineraryItem>lambdaQuery()
                .eq(ItineraryItem::getItineraryId, itineraryId)
                .orderByAsc(ItineraryItem::getDayNo)
                .orderByAsc(ItineraryItem::getSort));
        return list.stream().map(this::toVO).toList();
    }

    @Override
    public void add(Long itineraryId, ItemCreateDTO dto) {
        Itinerary itinerary = getOwnedItinerary(itineraryId);
        if (dto.getDayNo() > itinerary.getDays()) {
            throw new BadRequestException("天数超出行程范围");
        }
        ItineraryItem item = BeanUtils.copyBean(dto, ItineraryItem.class);
        item.setItineraryId(itineraryId);
        Integer maxSort = baseMapper.selectMaxSort(itineraryId, dto.getDayNo());
        item.setSort(maxSort == null ? 1 : maxSort + 1);
        save(item);
    }

    @Override
    public void update(Long itemId, ItemCreateDTO dto) {
        ItineraryItem item = getOwned(itemId);
        Itinerary itinerary = getOwnedItinerary(item.getItineraryId());
        if (dto.getDayNo() > itinerary.getDays()) {
            throw new BadRequestException("天数超出行程范围");
        }
        item.setDayNo(dto.getDayNo());
        item.setItemType(dto.getItemType());
        item.setRefId(dto.getRefId());
        item.setName(dto.getName());
        item.setAddress(dto.getAddress());
        item.setCoverImage(dto.getCoverImage());
        item.setStartTime(dto.getStartTime());
        item.setDurationMin(dto.getDurationMin());
        item.setRemark(dto.getRemark());
        updateById(item);
    }

    @Override
    public void remove(Long itemId) {
        ItineraryItem item = getOwned(itemId);
        removeById(item.getId());
    }

    private ItineraryItem getOwned(Long itemId) {
        ItineraryItem item = getById(itemId);
        if (item == null) {
            throw new BadRequestException("行程项不存在");
        }
        getOwnedItinerary(item.getItineraryId());
        return item;
    }

    /** 校验行程归属并返回 */
    private Itinerary getOwnedItinerary(Long itineraryId) {
        Itinerary itinerary = itineraryMapper.selectById(itineraryId);
        if (itinerary == null || !Objects.equals(itinerary.getUserId(), UserContext.getUserId())) {
            throw new BadRequestException("行程不存在");
        }
        return itinerary;
    }

    private ItemVO toVO(ItineraryItem item) {
        ItemVO vo = BeanUtils.copyBean(item, ItemVO.class);
        vo.setItemTypeDesc(switch (item.getItemType()) {
            case 1 -> "景点";
            case 2 -> "酒店";
            case 3 -> "交通";
            default -> "餐饮";
        });
        return vo;
    }
}
