package com.jx.review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.review.domain.dto.ReviewCreateDTO;
import com.jx.review.domain.po.Review;
import com.jx.review.domain.vo.ReviewStatsVO;
import com.jx.review.domain.vo.ReviewVO;

public interface IReviewService extends IService<Review> {

    /** 发表评价(同步更新供应方评分统计) */
    void create(ReviewCreateDTO dto);

    /** 目标评价分页 */
    PageDTO<ReviewVO> pageByTarget(PageQuery pageQuery, Integer targetType, Long targetId);

    /** 我的评价分页 */
    PageDTO<ReviewVO> pageMine(PageQuery pageQuery);

    /** 点赞/取消点赞 */
    boolean toggleLike(Long reviewId);

    /** 删除(本人或管理员) */
    void remove(Long reviewId);

    /** 审核(隐藏/显示) */
    void updateStatus(Long reviewId, Integer status);

    /** 目标评价统计 */
    ReviewStatsVO stats(Integer targetType, Long targetId);
}
