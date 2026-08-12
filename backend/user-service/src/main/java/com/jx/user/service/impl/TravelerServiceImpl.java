package com.jx.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.user.domain.dto.TravelerDTO;
import com.jx.user.domain.po.Traveler;
import com.jx.user.domain.vo.TravelerVO;
import com.jx.user.mapper.TravelerMapper;
import com.jx.user.service.ITravelerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TravelerServiceImpl extends ServiceImpl<TravelerMapper, Traveler> implements ITravelerService {

    @Override
    public List<TravelerVO> listMy() {
        List<Traveler> list = list(Wrappers.<Traveler>lambdaQuery()
                .eq(Traveler::getUserId, UserContext.getUserId())
                .orderByDesc(Traveler::getIsDefault)
                .orderByDesc(Traveler::getUpdateTime));
        return BeanUtils.copyList(list, TravelerVO.class);
    }

    @Override
    @Transactional
    public void add(TravelerDTO dto) {
        Long userId = UserContext.getUserId();
        if (Integer.valueOf(1).equals(dto.getIsDefault())) {
            baseMapper.clearDefault(userId);
        }
        Traveler traveler = BeanUtils.copyBean(dto, Traveler.class);
        traveler.setId(null);
        traveler.setUserId(userId);
        traveler.setIsDefault(Integer.valueOf(1).equals(dto.getIsDefault()) ? 1 : 0);
        save(traveler);
    }

    @Override
    @Transactional
    public void update(Long id, TravelerDTO dto) {
        Traveler traveler = getOwned(id);
        if (Integer.valueOf(1).equals(dto.getIsDefault())) {
            baseMapper.clearDefault(traveler.getUserId());
        }
        traveler.setName(dto.getName());
        traveler.setIdCardType(dto.getIdCardType());
        traveler.setIdCard(dto.getIdCard());
        traveler.setPhone(dto.getPhone());
        traveler.setIsDefault(Integer.valueOf(1).equals(dto.getIsDefault()) ? 1 : 0);
        updateById(traveler);
    }

    @Override
    public void remove(Long id) {
        Traveler traveler = getOwned(id);
        removeById(traveler.getId());
    }

    @Override
    @Transactional
    public void setDefault(Long id) {
        Traveler traveler = getOwned(id);
        baseMapper.clearDefault(traveler.getUserId());
        traveler.setIsDefault(1);
        updateById(traveler);
    }

    private Traveler getOwned(Long id) {
        Traveler traveler = getById(id);
        if (traveler == null || !traveler.getUserId().equals(UserContext.getUserId())) {
            throw new BadRequestException("旅客信息不存在");
        }
        return traveler;
    }
}
