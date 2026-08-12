package com.jx.review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.review.domain.dto.FavoriteDTO;
import com.jx.review.domain.po.Favorite;
import com.jx.review.domain.vo.FavoriteVO;

public interface IFavoriteService extends IService<Favorite> {

    void add(FavoriteDTO dto);

    void remove(Integer targetType, Long targetId);

    /** 是否已收藏 */
    boolean check(Integer targetType, Long targetId);

    PageDTO<FavoriteVO> pageMine(PageQuery pageQuery, Integer targetType);
}
