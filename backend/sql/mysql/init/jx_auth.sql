-- =====================================================
-- 行迹(JX) 认证授权库 jx_auth
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_auth DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_auth;

-- 登录账号
DROP TABLE IF EXISTS auth_account;
CREATE TABLE auth_account (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '账号ID(与user.id一致)',
    username    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
    role        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色:0普通用户 1管理员',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1启用 0禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone)
) ENGINE = InnoDB COMMENT ='登录账号表';

-- 验证码
DROP TABLE IF EXISTS auth_verify_code;
CREATE TABLE auth_verify_code (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    scene       VARCHAR(20)  NOT NULL COMMENT '场景:REGISTER/LOCAL_LOGIN/RESET',
    target      VARCHAR(100) NOT NULL COMMENT '接收方(手机号/邮箱)',
    channel     VARCHAR(10)  NOT NULL COMMENT '渠道:SMS/EMAIL',
    code        VARCHAR(10)  NOT NULL COMMENT '验证码',
    expire_time DATETIME     NOT NULL COMMENT '过期时间',
    used        TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已使用:0否 1是',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_target_scene (target, scene)
) ENGINE = InnoDB COMMENT ='验证码表';
