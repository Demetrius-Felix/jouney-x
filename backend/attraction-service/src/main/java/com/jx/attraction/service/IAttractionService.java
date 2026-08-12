package com.jx.attraction.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.api.dto.StatsDTO;
import com.jx.attraction.domain.dto.AttractionFormDTO;
import com.jx.attraction.domain.po.Attraction;
import com.jx.attraction.domain.vo.AttractionVO;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;

import java.util.List;

public interface IAttractionService extends IService<Attraction> {

    /** 前台分页查询(仅上架) */
    PageDTO<AttractionVO> pageAttractions(PageQuery pageQuery, String keyword, String city,
                                          Long categoryId, String level);

    /** 前台详情(含SKU与最低价) */
    AttractionVO getDetail(Long id);

    /** 管理员分页查询(含下架) */
    PageDTO<AttractionVO> pageAdmin(PageQuery pageQuery, String keyword, Integer status);

    void create(AttractionFormDTO dto);

    void update(Long id, AttractionFormDTO dto);

    /** 上下架 */
    void updateStatus(Long id, Integer status);

    /** 评价统计增量更新 */
    void updateStats(Long id, StatsDTO stats);
}
