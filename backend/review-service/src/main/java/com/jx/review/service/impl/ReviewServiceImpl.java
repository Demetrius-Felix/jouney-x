package com.jx.review.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.api.client.AttractionClient;
import com.jx.api.client.HotelClient;
import com.jx.api.dto.StatsDTO;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.exception.ForbiddenException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.review.domain.dto.ReviewCreateDTO;
import com.jx.review.domain.po.Review;
import com.jx.review.domain.po.ReviewLike;
import com.jx.review.domain.vo.ReviewStatsVO;
import com.jx.review.domain.vo.ReviewVO;
import com.jx.review.mapper.ReviewLikeMapper;
import com.jx.review.mapper.ReviewMapper;
import com.jx.review.service.IReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements IReviewService {

    private final ReviewLikeMapper reviewLikeMapper;
    private final AttractionClient attractionClient;
    private final HotelClient hotelClient;

    @Override
    @Transactional
    public void create(ReviewCreateDTO dto) {
        Long userId = UserContext.getUserId();
        Review review = BeanUtils.copyBean(dto, Review.class);
        review.setUserId(userId);
        review.setUserNickname(UserContext.getUsername());
        review.setLikeCount(0);
        review.setStatus(1);
        save(review);
        // 异步更新供应方评分统计(失败不影响评价主流程)
        try {
            StatsDTO stats = new StatsDTO();
            stats.setScoreDelta(dto.getRating().doubleValue());
            stats.setReviewCountDelta(1);
            if (Objects.equals(dto.getTargetType(), 1)) {
                attractionClient.updateStats(dto.getTargetId(), stats);
            } else if (Objects.equals(dto.getTargetType(), 2)) {
                hotelClient.updateStats(dto.getTargetId(), stats);
            }
        } catch (Exception e) {
            log.warn("更新供应方评价统计失败, target={}-{}", dto.getTargetType(), dto.getTargetId(), e);
        }
    }

    @Override
    public PageDTO<ReviewVO> pageByTarget(PageQuery pageQuery, Integer targetType, Long targetId) {
        var wrapper = Wrappers.<Review>lambdaQuery()
                .eq(Review::getTargetType, targetType)
                .eq(Review::getTargetId, targetId)
                .eq(Review::getStatus, 1);
        if ("like".equals(pageQuery.getSortBy())) {
            wrapper.orderByDesc(Review::getLikeCount);
        }
        wrapper.orderByDesc(Review::getCreateTime);
        Page<Review> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public PageDTO<ReviewVO> pageMine(PageQuery pageQuery) {
        var wrapper = Wrappers.<Review>lambdaQuery()
                .eq(Review::getUserId, UserContext.getUserId())
                .orderByDesc(Review::getCreateTime);
        Page<Review> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    @Transactional
    public boolean toggleLike(Long reviewId) {
        Review review = getById(reviewId);
        if (review == null || !Objects.equals(review.getStatus(), 1)) {
            throw new BadRequestException("评价不存在");
        }
        Long userId = UserContext.getUserId();
        ReviewLike like = reviewLikeMapper.selectOne(Wrappers.<ReviewLike>lambdaQuery()
                .eq(ReviewLike::getReviewId, reviewId)
                .eq(ReviewLike::getUserId, userId));
        if (like != null) {
            reviewLikeMapper.deleteById(like.getId());
            review.setLikeCount(Math.max(review.getLikeCount() - 1, 0));
            updateById(review);
            return false;
        }
        ReviewLike newLike = new ReviewLike();
        newLike.setReviewId(reviewId);
        newLike.setUserId(userId);
        reviewLikeMapper.insert(newLike);
        review.setLikeCount(review.getLikeCount() + 1);
        updateById(review);
        return true;
    }

    @Override
    public void remove(Long reviewId) {
        Review review = getById(reviewId);
        if (review == null) {
            throw new BadRequestException("评价不存在");
        }
        Long userId = UserContext.getUserId();
        if (!Objects.equals(review.getUserId(), userId) && !UserContext.isAdmin()) {
            throw new ForbiddenException("无权删除该评价");
        }
        removeById(reviewId);
        reviewLikeMapper.delete(Wrappers.<ReviewLike>lambdaQuery().eq(ReviewLike::getReviewId, reviewId));
    }

    @Override
    public void updateStatus(Long reviewId, Integer status) {
        Review review = new Review();
        review.setId(reviewId);
        review.setStatus(status);
        updateById(review);
    }

    @Override
    public ReviewStatsVO stats(Integer targetType, Long targetId) {
        ReviewMapper.StatsResult result = baseMapper.selectStats(targetType, targetId);
        ReviewStatsVO vo = new ReviewStatsVO();
        vo.setAvgRating(result == null ? null : result.avgRating);
        vo.setCount(result == null ? 0L : result.count);
        return vo;
    }

    private PageDTO<ReviewVO> toVOPage(Page<Review> page) {
        Set<Long> likedIds = likedReviewIds(page.getRecords());
        List<ReviewVO> list = page.getRecords().stream().map(r -> {
            ReviewVO vo = BeanUtils.copyBean(r, ReviewVO.class);
            vo.setLiked(likedIds.contains(r.getId()));
            return vo;
        }).toList();
        return PageDTO.of(list, page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    private Set<Long> likedReviewIds(List<Review> reviews) {
        Long userId = UserContext.getUserId();
        if (userId == null || reviews.isEmpty()) {
            return Set.of();
        }
        Set<Long> reviewIds = reviews.stream().map(Review::getId).collect(Collectors.toSet());
        return reviewLikeMapper.selectList(Wrappers.<ReviewLike>lambdaQuery()
                        .in(ReviewLike::getReviewId, reviewIds)
                        .eq(ReviewLike::getUserId, userId))
                .stream().map(ReviewLike::getReviewId).collect(Collectors.toSet());
    }
}
