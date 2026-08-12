package com.jx.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.user.domain.dto.TravelerDTO;
import com.jx.user.domain.po.Traveler;
import com.jx.user.domain.vo.TravelerVO;

import java.util.List;

public interface ITravelerService extends IService<Traveler> {

    /** 当前用户常用旅客列表(默认在前) */
    List<TravelerVO> listMy();

    void add(TravelerDTO dto);

    void update(Long id, TravelerDTO dto);

    void remove(Long id);

    void setDefault(Long id);
}
