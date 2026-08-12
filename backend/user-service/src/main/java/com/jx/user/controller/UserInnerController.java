package com.jx.user.controller;

import com.jx.api.dto.UserDTO;
import com.jx.common.domain.Result;
import com.jx.common.utils.BeanUtils;
import com.jx.user.domain.po.User;
import com.jx.user.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：仅允许其他服务通过 Feign 调用（不走网关）
 */
@RestController
@RequestMapping("/inner/users")
@RequiredArgsConstructor
public class UserInnerController {

    private final IUserService userService;

    /** 注册时同步创建用户资料 */
    @PostMapping
    public Result<Void> createUserProfile(@RequestBody UserDTO dto) {
        User user = BeanUtils.copyBean(dto, User.class);
        userService.save(user);
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<UserDTO> getUserById(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        return Result.ok(BeanUtils.copyBean(user, UserDTO.class));
    }
}
