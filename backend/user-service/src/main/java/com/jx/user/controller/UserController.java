package com.jx.user.controller;

import com.jx.common.domain.Result;
import com.jx.common.utils.UserContext;
import com.jx.user.domain.dto.UserProfileDTO;
import com.jx.user.domain.vo.UserVO;
import com.jx.user.service.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(userService.getMe());
    }

    @PutMapping("/me")
    public Result<Void> updateMe(@Valid @RequestBody UserProfileDTO dto) {
        userService.updateMe(dto);
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable("id") Long id) {
        return Result.ok(com.jx.common.utils.BeanUtils.copyBean(userService.getById(id), UserVO.class));
    }
}
