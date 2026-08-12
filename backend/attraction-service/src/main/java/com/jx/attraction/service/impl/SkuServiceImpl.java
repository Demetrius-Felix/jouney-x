package com.jx.attraction.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.attraction.domain.dto.SkuFormDTO;
import com.jx.attraction.domain.po.Attraction;
import com.jx.attraction.domain.po.AttractionSku;
import com.jx.attraction.domain.vo.SkuVO;
import com.jx.attraction.mapper.AttractionMapper;
import com.jx.attraction.mapper.SkuMapper;
import com.jx.attraction.service.ISkuService;
import com.jx.common.exception.BadRequestException;
import com.jx.common.exception.BizIllegalException;
import com.jx.common.utils.BeanUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkuServiceImpl extends ServiceImpl<SkuMapper, AttractionSku> implements ISkuService {

    private final AttractionMapper attractionMapper;

    @Override
    public List<SkuVO> listByAttraction(Long attractionId) {
        List<AttractionSku> list = list(Wrappers.<AttractionSku>lambdaQuery()
                .eq(AttractionSku::getAttractionId, attractionId)
                .eq(AttractionSku::getStatus, 1)
                .orderByAsc(AttractionSku::getPrice));
        return BeanUtils.copyList(list, SkuVO.class);
    }

    @Override
    public void add(Long attractionId, SkuFormDTO dto) {
        Long exists = attractionMapper.selectCount(
                Wrappers.<Attraction>lambdaQuery().eq(Attraction::getId, attractionId));
        if (exists == 0) {
            throw new BadRequestException("景点不存在");
        }
        AttractionSku sku = BeanUtils.copyBean(dto, AttractionSku.class);
        sku.setAttractionId(attractionId);
        sku.setSold(0);
        sku.setStatus(1);
        save(sku);
    }

    @Override
    public void update(Long skuId, SkuFormDTO dto) {
        AttractionSku sku = getById(skuId);
        if (sku == null) {
            throw new BadRequestException("门票不存在");
        }
        sku.setName(dto.getName());
        sku.setPrice(dto.getPrice());
        sku.setStock(dto.getStock());
        sku.setDescription(dto.getDescription());
        updateById(sku);
    }

    @Override
    public void updateStatus(Long skuId, Integer status) {
        AttractionSku sku = new AttractionSku();
        sku.setId(skuId);
        sku.setStatus(status);
        updateById(sku);
    }

    @Override
    public void deductStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("数量不合法");
        }
        int rows = baseMapper.deductStock(skuId, quantity);
        if (rows == 0) {
            throw new BizIllegalException("门票库存不足");
        }
    }

    @Override
    public void releaseStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            return;
        }
        baseMapper.releaseStock(skuId, quantity);
    }
}
