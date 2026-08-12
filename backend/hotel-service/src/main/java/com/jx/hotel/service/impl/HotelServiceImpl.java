package com.jx.hotel.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.api.dto.StatsDTO;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.CollUtils;
import com.jx.hotel.domain.dto.HotelFormDTO;
import com.jx.hotel.domain.po.Hotel;
import com.jx.hotel.domain.po.RoomType;
import com.jx.hotel.domain.vo.HotelVO;
import com.jx.hotel.domain.vo.RoomTypeVO;
import com.jx.hotel.mapper.HotelMapper;
import com.jx.hotel.mapper.RoomTypeMapper;
import com.jx.hotel.service.IHotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements IHotelService {

    private static final Set<String> SORTABLE = Set.of("score", "reviewCount", "price");

    private final RoomTypeMapper roomTypeMapper;

    @Override
    public PageDTO<HotelVO> pageHotels(PageQuery pageQuery, String keyword, String city, Integer starLevel) {
        var wrapper = Wrappers.<Hotel>lambdaQuery()
                .eq(Hotel::getStatus, 1)
                .like(StrUtil.isNotBlank(keyword), Hotel::getName, keyword)
                .eq(StrUtil.isNotBlank(city), Hotel::getCity, city)
                .eq(starLevel != null, Hotel::getStarLevel, starLevel);
        applySort(wrapper, pageQuery);
        Page<Hotel> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public HotelVO getDetail(Long id) {
        Hotel hotel = getById(id);
        if (hotel == null || !Objects.equals(hotel.getStatus(), 1)) {
            throw new BadRequestException("酒店不存在或已停业");
        }
        HotelVO vo = toVO(hotel);
        List<RoomType> roomTypes = roomTypeMapper.selectList(Wrappers.<RoomType>lambdaQuery()
                .eq(RoomType::getHotelId, id)
                .eq(RoomType::getStatus, 1)
                .orderByAsc(RoomType::getPrice));
        vo.setRoomTypes(BeanUtils.copyList(roomTypes, RoomTypeVO.class));
        return vo;
    }

    @Override
    public List<String> listCities() {
        return baseMapper.selectObjs(Wrappers.<Hotel>lambdaQuery()
                .select(Hotel::getCity)
                .eq(Hotel::getStatus, 1)
                .groupBy(Hotel::getCity)).stream().map(o -> (String) o).toList();
    }

    @Override
    public PageDTO<HotelVO> pageAdmin(PageQuery pageQuery, String keyword, Integer status) {
        var wrapper = Wrappers.<Hotel>lambdaQuery()
                .like(StrUtil.isNotBlank(keyword), Hotel::getName, keyword)
                .eq(status != null, Hotel::getStatus, status)
                .orderByDesc(Hotel::getUpdateTime);
        Page<Hotel> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public void create(HotelFormDTO dto) {
        Hotel hotel = BeanUtils.copyBean(dto, Hotel.class);
        hotel.setScore(new BigDecimal("5.0"));
        hotel.setReviewCount(0);
        hotel.setStatus(1);
        save(hotel);
    }

    @Override
    public void update(Long id, HotelFormDTO dto) {
        Hotel hotel = getById(id);
        if (hotel == null) {
            throw new BadRequestException("酒店不存在");
        }
        BeanUtils.copyBean(dto, hotel);
        updateById(hotel);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setStatus(status);
        updateById(hotel);
    }

    @Override
    public void updateStats(Long id, StatsDTO stats) {
        Hotel hotel = getById(id);
        if (hotel == null) {
            return;
        }
        int countDelta = stats.getReviewCountDelta() == null ? 0 : stats.getReviewCountDelta();
        double scoreDelta = stats.getScoreDelta() == null ? 0 : stats.getScoreDelta();
        int oldCount = hotel.getReviewCount() == null ? 0 : hotel.getReviewCount();
        double oldScore = hotel.getScore() == null ? 5.0 : hotel.getScore().doubleValue();
        double newScore = oldCount + countDelta > 0
                ? Math.round(((oldScore * oldCount + scoreDelta) / (oldCount + countDelta)) * 10.0) / 10.0
                : oldScore;
        baseMapper.updateStats(id, BigDecimal.valueOf(newScore).setScale(1, RoundingMode.HALF_UP),
                oldCount + countDelta);
    }

    private void applySort(LambdaQueryWrapper<Hotel> wrapper, PageQuery pageQuery) {
        String sortBy = pageQuery.getSortBy();
        boolean asc = Boolean.TRUE.equals(pageQuery.getIsAsc());
        if ("price".equals(sortBy)) {
            // 价格排序需关联房型最低价，此处按评分回退排序
            wrapper.orderByDesc(Hotel::getScore).orderByDesc(Hotel::getId);
        } else if ("score".equals(sortBy)) {
            wrapper.orderBy(true, asc, Hotel::getScore).orderByDesc(Hotel::getId);
        } else if ("reviewCount".equals(sortBy)) {
            wrapper.orderBy(true, asc, Hotel::getReviewCount).orderByDesc(Hotel::getId);
        } else {
            wrapper.orderByDesc(Hotel::getScore).orderByDesc(Hotel::getId);
        }
    }

    private PageDTO<HotelVO> toVOPage(Page<Hotel> page) {
        List<HotelVO> list = page.getRecords().stream().map(this::toVO).toList();
        return PageDTO.of(list, page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    private HotelVO toVO(Hotel hotel) {
        HotelVO vo = BeanUtils.copyBean(hotel, HotelVO.class);
        List<Long> ids = List.of(hotel.getId());
        if (CollUtils.isNotEmpty(ids)) {
            Map<Long, BigDecimal> minPriceMap = roomTypeMapper.selectMinPriceByHotelIds(ids).stream()
                    .collect(Collectors.toMap(
                            m -> ((Number) m.get("hotelId")).longValue(),
                            m -> new BigDecimal(m.get("minPrice").toString()),
                            (a, b) -> a));
            vo.setMinPrice(minPriceMap.get(hotel.getId()));
        }
        return vo;
    }
}
