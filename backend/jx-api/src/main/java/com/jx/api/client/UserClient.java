package com.jx.api.client;

import com.jx.api.config.DefaultFeignConfig;
import com.jx.api.dto.UserDTO;
import com.jx.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-service", configuration = DefaultFeignConfig.class)
public interface UserClient {

    /** 注册时同步创建用户资料 */
    @PostMapping("/inner/users")
    Result<Void> createUserProfile(@RequestBody UserDTO dto);

    @GetMapping("/inner/users/{id}")
    Result<UserDTO> getUserById(@PathVariable("id") Long id);
}
