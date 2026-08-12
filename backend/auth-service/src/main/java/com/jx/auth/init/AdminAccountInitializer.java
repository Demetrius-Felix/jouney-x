package com.jx.auth.init;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jx.auth.domain.po.Account;
import com.jx.auth.mapper.AccountMapper;
import com.jx.common.constants.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初始化管理员账号: admin / admin123
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminAccountInitializer implements ApplicationRunner {

    /** 管理员固定ID（避开自增1号，与种子演示用户隔离） */
    public static final long ADMIN_ID = 900000000L;

    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        Long count = accountMapper.selectCount(
                Wrappers.<Account>lambdaQuery().eq(Account::getUsername, "admin"));
        if (count > 0) {
            return;
        }
        Account admin = new Account();
        // 使用固定高ID，避免与种子演示用户(1号)重合
        admin.setId(AdminAccountInitializer.ADMIN_ID);
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(CommonConstants.ROLE_ADMIN);
        admin.setStatus(1);
        accountMapper.insert(admin);
        log.info("已初始化管理员账号: admin / admin123 (id={})", ADMIN_ID);
    }
}
