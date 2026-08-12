package com.jx.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.user.domain.dto.AddressDTO;
import com.jx.user.domain.po.Address;
import com.jx.user.domain.vo.AddressVO;
import com.jx.user.mapper.AddressMapper;
import com.jx.user.service.IAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements IAddressService {

    @Override
    public List<AddressVO> listMy() {
        List<Address> list = list(Wrappers.<Address>lambdaQuery()
                .eq(Address::getUserId, UserContext.getUserId())
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getUpdateTime));
        return BeanUtils.copyList(list, AddressVO.class);
    }

    @Override
    @Transactional
    public void add(AddressDTO dto) {
        Long userId = UserContext.getUserId();
        if (Integer.valueOf(1).equals(dto.getIsDefault())) {
            baseMapper.clearDefault(userId);
        }
        Address address = BeanUtils.copyBean(dto, Address.class);
        address.setId(null);
        address.setUserId(userId);
        address.setIsDefault(Integer.valueOf(1).equals(dto.getIsDefault()) ? 1 : 0);
        save(address);
    }

    @Override
    @Transactional
    public void update(Long id, AddressDTO dto) {
        Address address = getOwned(id);
        if (Integer.valueOf(1).equals(dto.getIsDefault())) {
            baseMapper.clearDefault(address.getUserId());
        }
        address.setReceiver(dto.getReceiver());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(Integer.valueOf(1).equals(dto.getIsDefault()) ? 1 : 0);
        updateById(address);
    }

    @Override
    public void remove(Long id) {
        Address address = getOwned(id);
        removeById(address.getId());
    }

    @Override
    @Transactional
    public void setDefault(Long id) {
        Address address = getOwned(id);
        baseMapper.clearDefault(address.getUserId());
        address.setIsDefault(1);
        updateById(address);
    }

    private Address getOwned(Long id) {
        Address address = getById(id);
        if (address == null || !address.getUserId().equals(UserContext.getUserId())) {
            throw new BadRequestException("地址不存在");
        }
        return address;
    }
}
