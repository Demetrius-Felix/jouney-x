package com.jx.auth.controller;

import com.jx.auth.domain.dto.LoginDTO;
import com.jx.auth.domain.dto.RefreshDTO;
import com.jx.auth.domain.dto.RegisterDTO;
import com.jx.auth.domain.dto.SendCodeDTO;
import com.jx.auth.domain.vo.LoginVO;
import com.jx.auth.service.IAuthService;
import com.jx.common.domain.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    @PostMapping("/code")
    public Result<String> sendCode(@Valid @RequestBody SendCodeDTO dto) {
        return Result.ok(authService.sendCode(dto));
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@Valid @RequestBody RefreshDTO dto) {
        return Result.ok(authService.refresh(dto.getRefreshToken()));
    }
}
