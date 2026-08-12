package com.jx.attraction.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.api.dto.StatsDTO;
import com.jx.attraction.domain.dto.AttractionFormDTO;
import com.jx.attraction.domain.po.Attraction;
import com.jx.attraction.domain.po.AttractionCategory;
import com.jx.attraction.domain.po.AttractionSku;
import com.jx.attraction.domain.vo.AttractionVO;
import com.jx.attraction.domain.vo.SkuVO;
import com.jx.attraction.mapper.AttractionMapper;
import com.jx.attraction.mapper.CategoryMapper;
import com.jx.attraction.mapper.SkuMapper;
import com.jx.attraction.service.IAttractionService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.CollUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttractionServiceImpl extends ServiceImpl<AttractionMapper, Attraction> implements IAttractionService {

    private static final Set<String> SORTABLE = Set.of("score", "reviewCount");

    private final SkuMapper skuMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageDTO<AttractionVO> pageAttractions(PageQuery pageQuery, String keyword, String city,
                                                 Long categoryId, String level) {
        var wrapper = Wrappers.<Attraction>lambdaQuery()
                .eq(Attraction::getStatus, 1)
                .like(StrUtil.isNotBlank(keyword), Attraction::getName, keyword)
                .like(StrUtil.isNotBlank(city), Attraction::getCity, city)
                .eq(categoryId != null, Attraction::getCategoryId, categoryId)
                .eq(StrUtil.isNotBlank(level), Attraction::getLevel, level);
        applySort(wrapper, pageQuery);
        Page<Attraction> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public AttractionVO getDetail(Long id) {
        Attraction attraction = getById(id);
        if (attraction == null || !Objects.equals(attraction.getStatus(), 1)) {
            throw new BadRequestException("景点不存在或已下架");
        }
        return toVO(attraction, true);
    }

    @Override
    public PageDTO<AttractionVO> pageAdmin(PageQuery pageQuery, String keyword, Integer status) {
        var wrapper = Wrappers.<Attraction>lambdaQuery()
                .like(StrUtil.isNotBlank(keyword), Attraction::getName, keyword)
                .eq(status != null, Attraction::getStatus, status)
                .orderByDesc(Attraction::getUpdateTime);
        Page<Attraction> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public void create(AttractionFormDTO dto) {
        Attraction attraction = BeanUtils.copyBean(dto, Attraction.class);
        attraction.setScore(new BigDecimal("5.0"));
        attraction.setReviewCount(0);
        attraction.setStatus(1);
        save(attraction);
    }

    @Override
    public void update(Long id, AttractionFormDTO dto) {
        Attraction attraction = getById(id);
        if (attraction == null) {
            throw new BadRequestException("景点不存在");
        }
        BeanUtils.copyBean(dto, attraction);
        updateById(attraction);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BadRequestException("非法的状态值");
        }
        Attraction attraction = new Attraction();
        attraction.setId(id);
        attraction.setStatus(status);
        updateById(attraction);
    }

    @Override
    public void updateStats(Long id, StatsDTO stats) {
        Attraction attraction = getById(id);
        if (attraction == null) {
            return;
        }
        int countDelta = stats.getReviewCountDelta() == null ? 0 : stats.getReviewCountDelta();
        double scoreDelta = stats.getScoreDelta() == null ? 0 : stats.getScoreDelta();
        int oldCount = attraction.getReviewCount() == null ? 0 : attraction.getReviewCount();
        double oldScore = attraction.getScore() == null ? 5.0 : attraction.getScore().doubleValue();
        double newScore = oldCount + countDelta > 0
                ? Math.round(((oldScore * oldCount + scoreDelta) / (oldCount + countDelta)) * 10.0) / 10.0
                : oldScore;
        baseMapper.updateStats(id, BigDecimal.valueOf(newScore).setScale(1, RoundingMode.HALF_UP),
                oldCount + countDelta);
    }

    private void applySort(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Attraction> wrapper,
                           PageQuery pageQuery) {
        String sortBy = pageQuery.getSortBy();
        boolean asc = Boolean.TRUE.equals(pageQuery.getIsAsc());
        if (StrUtil.isNotBlank(sortBy) && SORTABLE.contains(sortBy)) {
            if ("score".equals(sortBy)) {
                wrapper.orderBy(true, asc, Attraction::getScore).orderByDesc(Attraction::getId);
            } else {
                wrapper.orderBy(true, asc, Attraction::getReviewCount).orderByDesc(Attraction::getId);
            }
        } else {
            wrapper.orderByDesc(Attraction::getScore).orderByDesc(Attraction::getId);
        }
    }

    private PageDTO<AttractionVO> toVOPage(Page<Attraction> page) {
        List<AttractionVO> list = page.getRecords().stream().map(a -> toVO(a, false)).toList();
        return PageDTO.of(list, page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    private AttractionVO toVO(Attraction attraction, boolean withSkus) {
        AttractionVO vo = BeanUtils.copyBean(attraction, AttractionVO.class);
        AttractionCategory category = categoryMapper.selectById(attraction.getCategoryId());
        vo.setCategoryName(category == null ? null : category.getName());
        // 最低价
        Map<Long, BigDecimal> minPriceMap = minPriceMap(List.of(attraction.getId()));
        vo.setMinPrice(minPriceMap.get(attraction.getId()));
        if (withSkus) {
            List<AttractionSku> skus = skuMapper.selectList(Wrappers.<AttractionSku>lambdaQuery()
                    .eq(AttractionSku::getAttractionId, attraction.getId())
                    .eq(AttractionSku::getStatus, 1)
                    .orderByAsc(AttractionSku::getPrice));
            vo.setSkus(BeanUtils.copyList(skus, SkuVO.class));
        }
        return vo;
    }

    private Map<Long, BigDecimal> minPriceMap(List<Long> ids) {
        if (CollUtils.isEmpty(ids)) {
            return Map.of();
        }
        return skuMapper.selectMinPriceByAttractionIds(ids).stream()
                .collect(Collectors.toMap(
                        m -> ((Number) m.get("attractionId")).longValue(),
                        m -> new BigDecimal(m.get("minPrice").toString()),
                        (a, b) -> a));
    }
}
