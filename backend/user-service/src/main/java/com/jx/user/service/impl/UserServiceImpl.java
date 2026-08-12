package com.jx.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.user.domain.dto.UserProfileDTO;
import com.jx.user.domain.po.User;
import com.jx.user.domain.vo.UserVO;
import com.jx.user.mapper.UserMapper;
import com.jx.user.service.IUserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public UserVO getMe() {
        User user = getById(UserContext.getUserId());
        if (user == null) {
            throw new BadRequestException("用户资料不存在");
        }
        return BeanUtils.copyBean(user, UserVO.class);
    }

    @Override
    public void updateMe(UserProfileDTO dto) {
        Long userId = UserContext.getUserId();
        User user = new User();
        user.setId(userId);
        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setGender(dto.getGender());
        user.setBirthday(dto.getBirthday());
        user.setCity(dto.getCity());
        updateById(user);
    }

    @Override
    public PageDTO<UserVO> pageUsers(PageQuery pageQuery, String keyword, Integer level) {
        var wrapper = Wrappers.<User>lambdaQuery()
                .like(StrUtil.isNotBlank(keyword), User::getNickname, keyword)
                .eq(level != null, User::getLevel, level)
                .orderByDesc(User::getCreateTime);
        Page<User> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return BeanUtils.toBeanPage(page, UserVO.class);
    }
}
