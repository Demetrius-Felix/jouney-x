package com.jx.attraction.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.attraction.domain.dto.CategoryFormDTO;
import com.jx.attraction.domain.po.AttractionCategory;
import com.jx.attraction.domain.vo.CategoryVO;

import java.util.List;

public interface ICategoryService extends IService<AttractionCategory> {

    List<CategoryVO> listEnabled();

    void create(CategoryFormDTO dto);

    void update(Long id, CategoryFormDTO dto);

    void updateStatus(Long id, Integer status);
}
