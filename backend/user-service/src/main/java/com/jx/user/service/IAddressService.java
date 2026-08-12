package com.jx.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.user.domain.dto.AddressDTO;
import com.jx.user.domain.po.Address;
import com.jx.user.domain.vo.AddressVO;

import java.util.List;

public interface IAddressService extends IService<Address> {

    /** 当前用户地址列表(默认在前) */
    List<AddressVO> listMy();

    void add(AddressDTO dto);

    void update(Long id, AddressDTO dto);

    void remove(Long id);

    void setDefault(Long id);
}
