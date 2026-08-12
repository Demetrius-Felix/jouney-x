package com.jx.review.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.review.domain.dto.FavoriteDTO;
import com.jx.review.domain.po.Favorite;
import com.jx.review.domain.vo.FavoriteVO;
import com.jx.review.mapper.FavoriteMapper;
import com.jx.review.service.IFavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements IFavoriteService {

    @Override
    @Transactional
    public void add(FavoriteDTO dto) {
        Long userId = UserContext.getUserId();
        Long exists = baseMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, dto.getTargetType())
                .eq(Favorite::getTargetId, dto.getTargetId()));
        if (exists > 0) {
            return;
        }
        Favorite favorite = BeanUtils.copyBean(dto, Favorite.class);
        favorite.setUserId(userId);
        save(favorite);
    }

    @Override
    public void remove(Integer targetType, Long targetId) {
        remove(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, UserContext.getUserId())
                .eq(Favorite::getTargetType, targetType)
                .eq(Favorite::getTargetId, targetId));
    }

    @Override
    public boolean check(Integer targetType, Long targetId) {
        Long count = baseMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, UserContext.getUserId())
                .eq(Favorite::getTargetType, targetType)
                .eq(Favorite::getTargetId, targetId));
        return count > 0;
    }

    @Override
    public PageDTO<FavoriteVO> pageMine(PageQuery pageQuery, Integer targetType) {
        var wrapper = Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, UserContext.getUserId())
                .eq(targetType != null, Favorite::getTargetType, targetType)
                .orderByDesc(Favorite::getCreateTime);
        return BeanUtils.toBeanPage(page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageQuery.getPage(), pageQuery.getPageSize()), wrapper), FavoriteVO.class);
    }
}
