-- =====================================================
-- 行迹(JX) 行程库 jx_itinerary
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_itinerary DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_itinerary;

-- 行程
DROP TABLE IF EXISTS itinerary;
CREATE TABLE itinerary (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL COMMENT '创建人用户ID',
    title       VARCHAR(100) NOT NULL COMMENT '行程标题',
    city        VARCHAR(50)  DEFAULT NULL COMMENT '目的地城市',
    start_date  DATE         DEFAULT NULL COMMENT '开始日期',
    end_date    DATE         DEFAULT NULL COMMENT '结束日期',
    days        INT          NOT NULL DEFAULT 1 COMMENT '行程天数',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1草稿 2已发布',
    shared      TINYINT      NOT NULL DEFAULT 0 COMMENT '是否公开分享:0否 1是',
    cover_image VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user (user_id),
    KEY idx_shared (shared, status)
) ENGINE = InnoDB COMMENT ='行程表';

-- 行程项
DROP TABLE IF EXISTS itinerary_item;
CREATE TABLE itinerary_item (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    itinerary_id BIGINT       NOT NULL COMMENT '行程ID',
    day_no       INT          NOT NULL DEFAULT 1 COMMENT '第几天',
    sort         INT          NOT NULL DEFAULT 0 COMMENT '当天排序',
    item_type    TINYINT      NOT NULL COMMENT '类型:1景点 2酒店 3交通 4餐饮',
    ref_id       BIGINT       DEFAULT NULL COMMENT '关联业务ID',
    name         VARCHAR(100) NOT NULL COMMENT '名称快照',
    address      VARCHAR(200) DEFAULT NULL COMMENT '地址',
    cover_image  VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    start_time   VARCHAR(10)  DEFAULT NULL COMMENT '开始时间(HH:mm)',
    duration_min INT          DEFAULT NULL COMMENT '预计耗时(分钟)',
    remark       VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_itinerary (itinerary_id, day_no, sort)
) ENGINE = InnoDB COMMENT ='行程项表';

-- ---------- 种子数据 ----------
INSERT INTO itinerary (id, user_id, title, city, start_date, end_date, days, status, shared, cover_image) VALUES
(1, 1, '北京经典三日游', '北京', '2026-08-15', '2026-08-17', 3, 2, 1, 'https://cdn.example.com/attraction/gugong.jpg');

INSERT INTO itinerary_item (id, itinerary_id, day_no, sort, item_type, ref_id, name, address, cover_image, start_time, duration_min, remark) VALUES
(1, 1, 1, 1, 1, 1, '故宫博物院', '北京市东城区景山前街4号', 'https://cdn.example.com/attraction/gugong.jpg', '09:00', 240, '提前7天预约门票'),
(2, 1, 1, 2, 4, NULL, '四季民福烤鸭店(故宫店)', '北京市东城区南池子大街11号', NULL, '13:00', 90, '推荐招牌烤鸭'),
(3, 1, 2, 1, 1, 2, '颐和园', '北京市海淀区新建宫门路19号', 'https://cdn.example.com/attraction/yiheyuan.jpg', '09:00', 210, '租讲解器'),
(4, 1, 3, 1, 3, 1, 'CA1234 北京→上海', '首都国际机场T3', NULL, '08:30', 150, '提前2小时到机场');
