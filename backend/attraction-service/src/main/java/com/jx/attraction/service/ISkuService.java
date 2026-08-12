package com.jx.attraction.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.attraction.domain.dto.SkuFormDTO;
import com.jx.attraction.domain.po.AttractionSku;
import com.jx.attraction.domain.vo.SkuVO;

import java.util.List;

public interface ISkuService extends IService<AttractionSku> {

    List<SkuVO> listByAttraction(Long attractionId);

    void add(Long attractionId, SkuFormDTO dto);

    void update(Long skuId, SkuFormDTO dto);

    void updateStatus(Long skuId, Integer status);

    /** 扣减库存 */
    void deductStock(Long skuId, Integer quantity);

    /** 释放库存 */
    void releaseStock(Long skuId, Integer quantity);
}
