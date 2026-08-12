package com.jx.attraction.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.attraction.domain.dto.CategoryFormDTO;
import com.jx.attraction.domain.po.AttractionCategory;
import com.jx.attraction.domain.vo.CategoryVO;
import com.jx.attraction.mapper.CategoryMapper;
import com.jx.attraction.service.ICategoryService;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, AttractionCategory> implements ICategoryService {

    @Override
    public List<CategoryVO> listEnabled() {
        List<AttractionCategory> list = list(Wrappers.<AttractionCategory>lambdaQuery()
                .eq(AttractionCategory::getStatus, 1)
                .orderByAsc(AttractionCategory::getSort)
                .orderByAsc(AttractionCategory::getId));
        return BeanUtils.copyList(list, CategoryVO.class);
    }

    @Override
    public void create(CategoryFormDTO dto) {
        AttractionCategory category = BeanUtils.copyBean(dto, AttractionCategory.class);
        category.setStatus(1);
        save(category);
    }

    @Override
    public void update(Long id, CategoryFormDTO dto) {
        AttractionCategory category = getById(id);
        if (category == null) {
            throw new BadRequestException("分类不存在");
        }
        category.setName(dto.getName());
        category.setSort(dto.getSort());
        updateById(category);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        AttractionCategory category = new AttractionCategory();
        category.setId(id);
        category.setStatus(status);
        updateById(category);
    }
}
