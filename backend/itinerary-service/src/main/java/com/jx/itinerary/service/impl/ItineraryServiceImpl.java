package com.jx.itinerary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.itinerary.domain.dto.ItineraryCreateDTO;
import com.jx.itinerary.domain.dto.ItineraryUpdateDTO;
import com.jx.itinerary.domain.po.Itinerary;
import com.jx.itinerary.domain.po.ItineraryItem;
import com.jx.itinerary.domain.vo.ItineraryVO;
import com.jx.itinerary.domain.vo.ItemVO;
import com.jx.itinerary.mapper.ItineraryItemMapper;
import com.jx.itinerary.mapper.ItineraryMapper;
import com.jx.itinerary.service.IItineraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ItineraryServiceImpl extends ServiceImpl<ItineraryMapper, Itinerary> implements IItineraryService {

    private final ItineraryItemMapper itemMapper;

    @Override
    public PageDTO<ItineraryVO> pageMine(PageQuery pageQuery, Integer status) {
        var wrapper = Wrappers.<Itinerary>lambdaQuery()
                .eq(Itinerary::getUserId, UserContext.getUserId())
                .eq(status != null, Itinerary::getStatus, status)
                .orderByDesc(Itinerary::getUpdateTime);
        Page<Itinerary> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page, false);
    }

    @Override
    public PageDTO<ItineraryVO> pageShared(PageQuery pageQuery) {
        var wrapper = Wrappers.<Itinerary>lambdaQuery()
                .eq(Itinerary::getStatus, 2)
                .eq(Itinerary::getShared, 1)
                .orderByDesc(Itinerary::getCreateTime);
        Page<Itinerary> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page, false);
    }

    @Override
    public ItineraryVO getDetail(Long id) {
        Itinerary itinerary = getById(id);
        if (itinerary == null) {
            throw new BadRequestException("行程不存在");
        }
        // 非本人且未公开的行程不可查看
        Long userId = UserContext.getUserId();
        boolean isOwner = userId != null && Objects.equals(userId, itinerary.getUserId());
        boolean isSharedPublic = Objects.equals(itinerary.getStatus(), 2) && Objects.equals(itinerary.getShared(), 1);
        if (!isOwner && !isSharedPublic) {
            throw new BadRequestException("行程不存在或未公开");
        }
        return toVO(itinerary, true);
    }

    @Override
    public ItineraryVO create(ItineraryCreateDTO dto) {
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BadRequestException("结束日期不能早于开始日期");
        }
        Itinerary itinerary = BeanUtils.copyBean(dto, Itinerary.class);
        itinerary.setUserId(UserContext.getUserId());
        itinerary.setDays((int) (ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1));
        itinerary.setStatus(1);
        save(itinerary);
        return toVO(itinerary, false);
    }

    @Override
    public void update(Long id, ItineraryUpdateDTO dto) {
        Itinerary itinerary = getOwned(id);
        if (dto.getStartDate() != null && dto.getEndDate() != null && dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BadRequestException("结束日期不能早于开始日期");
        }
        itinerary.setTitle(dto.getTitle());
        itinerary.setCity(dto.getCity());
        itinerary.setCoverImage(dto.getCoverImage());
        itinerary.setShared(dto.getShared());
        if (dto.getStartDate() != null) {
            itinerary.setStartDate(dto.getStartDate());
            itinerary.setDays((int) (ChronoUnit.DAYS.between(
                    dto.getStartDate(), dto.getEndDate() == null ? itinerary.getEndDate() : dto.getEndDate()) + 1));
        }
        if (dto.getEndDate() != null) {
            itinerary.setEndDate(dto.getEndDate());
            itinerary.setDays((int) (ChronoUnit.DAYS.between(
                    itinerary.getStartDate(), dto.getEndDate()) + 1));
        }
        updateById(itinerary);
    }

    @Override
    public void remove(Long id) {
        Itinerary itinerary = getOwned(id);
        removeById(itinerary.getId());
        itemMapper.delete(Wrappers.<ItineraryItem>lambdaQuery()
                .eq(ItineraryItem::getItineraryId, id));
    }

    @Override
    public void publish(Long id) {
        Itinerary itinerary = getOwned(id);
        if (Objects.equals(itinerary.getStatus(), 2)) {
            throw new BadRequestException("行程已发布");
        }
        itinerary.setStatus(2);
        updateById(itinerary);
    }

    @Override
    public Itinerary getOwned(Long id) {
        Itinerary itinerary = getById(id);
        if (itinerary == null || !Objects.equals(itinerary.getUserId(), UserContext.getUserId())) {
            throw new BadRequestException("行程不存在");
        }
        return itinerary;
    }

    private PageDTO<ItineraryVO> toVOPage(Page<Itinerary> page, boolean withItems) {
        List<ItineraryVO> list = page.getRecords().stream().map(i -> toVO(i, withItems)).toList();
        return PageDTO.of(list, page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    private ItineraryVO toVO(Itinerary itinerary, boolean withItems) {
        ItineraryVO vo = BeanUtils.copyBean(itinerary, ItineraryVO.class);
        if (withItems) {
            List<ItineraryItem> items = itemMapper.selectList(Wrappers.<ItineraryItem>lambdaQuery()
                    .eq(ItineraryItem::getItineraryId, itinerary.getId())
                    .orderByAsc(ItineraryItem::getDayNo)
                    .orderByAsc(ItineraryItem::getSort));
            vo.setItems(items.stream().map(item -> {
                ItemVO itemVO = BeanUtils.copyBean(item, ItemVO.class);
                itemVO.setItemTypeDesc(switch (item.getItemType()) {
                    case 1 -> "景点";
                    case 2 -> "酒店";
                    case 3 -> "交通";
                    default -> "餐饮";
                });
                return itemVO;
            }).toList());
        }
        return vo;
    }
}
