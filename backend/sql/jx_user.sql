-- =====================================================
-- 行迹(JX) 用户库 jx_user
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_user;

-- 用户资料(与auth_account.id一一对应)
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    id          BIGINT PRIMARY KEY COMMENT '用户ID(与auth_account.id一致)',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    avatar      VARCHAR(500) DEFAULT NULL COMMENT '头像',
    gender      TINYINT      DEFAULT 0 COMMENT '性别:0未知 1男 2女',
    birthday    DATE         DEFAULT NULL COMMENT '生日',
    city        VARCHAR(50)  DEFAULT NULL COMMENT '所在城市',
    level       TINYINT      NOT NULL DEFAULT 1 COMMENT '会员等级:1-5',
    points      INT          NOT NULL DEFAULT 0 COMMENT '积分',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1正常 0禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB COMMENT ='用户资料表';

-- 收货/联系人地址
DROP TABLE IF EXISTS user_address;
CREATE TABLE user_address (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL COMMENT '用户ID',
    receiver    VARCHAR(50) NOT NULL COMMENT '收货人',
    phone       VARCHAR(20) NOT NULL COMMENT '联系电话',
    province    VARCHAR(50) DEFAULT NULL COMMENT '省',
    city        VARCHAR(50) DEFAULT NULL COMMENT '市',
    district    VARCHAR(50) DEFAULT NULL COMMENT '区县',
    detail      VARCHAR(200) DEFAULT NULL COMMENT '详细地址',
    is_default  TINYINT     NOT NULL DEFAULT 0 COMMENT '是否默认:0否 1是',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user (user_id)
) ENGINE = InnoDB COMMENT ='用户地址表';

-- 常用旅客
DROP TABLE IF EXISTS user_traveler;
CREATE TABLE user_traveler (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT      NOT NULL COMMENT '用户ID',
    name         VARCHAR(50) NOT NULL COMMENT '旅客姓名',
    id_card_type TINYINT     NOT NULL DEFAULT 0 COMMENT '证件类型:0身份证 1护照',
    id_card      VARCHAR(30) NOT NULL COMMENT '证件号码',
    phone        VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    is_default   TINYINT     NOT NULL DEFAULT 0 COMMENT '是否常用:0否 1是',
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user (user_id)
) ENGINE = InnoDB COMMENT ='常用旅客表';

-- 种子数据
INSERT INTO `user` (id, nickname, avatar, gender, city, level, points, status)
VALUES (1, '旅行者小王', 'https://cdn.example.com/avatar/1.png', 1, '北京', 3, 1200, 1);

-- 管理员资料(与 auth_account.admin 的固定ID 900000000 对应)
INSERT INTO `user` (id, nickname, avatar, gender, city, level, points, status)
VALUES (900000000, '平台管理员', 'https://cdn.example.com/avatar/admin.png', 0, '北京', 1, 0, 1);

INSERT INTO user_address (user_id, receiver, phone, province, city, district, detail, is_default)
VALUES (1, '王小明', '13800138000', '北京市', '北京市', '朝阳区', '望京街道XX小区1号楼', 1);

INSERT INTO user_traveler (user_id, name, id_card_type, id_card, phone, is_default)
VALUES (1, '王小明', 0, '110101199001011234', '13800138000', 1);
