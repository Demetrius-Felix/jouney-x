package com.jx.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.user.domain.dto.UserProfileDTO;
import com.jx.user.domain.po.User;
import com.jx.user.domain.vo.UserVO;

public interface IUserService extends IService<User> {

    /** 当前登录用户资料 */
    UserVO getMe();

    /** 更新当前登录用户资料 */
    void updateMe(UserProfileDTO dto);

    /** 管理员分页查询 */
    PageDTO<UserVO> pageUsers(PageQuery pageQuery, String keyword, Integer level);
}
