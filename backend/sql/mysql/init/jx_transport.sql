-- =====================================================
-- 行迹(JX) 交通库 jx_transport
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_transport DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_transport;

-- 班次(航班/车次)
DROP TABLE IF EXISTS transport;
CREATE TABLE transport (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    type         TINYINT       NOT NULL COMMENT '类型:1航班 2火车',
    code         VARCHAR(20)   NOT NULL COMMENT '航班号/车次号',
    from_city    VARCHAR(50)   NOT NULL COMMENT '出发城市',
    to_city      VARCHAR(50)   NOT NULL COMMENT '到达城市',
    from_station VARCHAR(50)   DEFAULT NULL COMMENT '出发站/机场',
    to_station   VARCHAR(50)   DEFAULT NULL COMMENT '到达站/机场',
    depart_time  DATETIME      NOT NULL COMMENT '出发时间',
    arrive_time  DATETIME      NOT NULL COMMENT '到达时间',
    duration_min INT           DEFAULT NULL COMMENT '耗时(分钟)',
    carrier      VARCHAR(50)   DEFAULT NULL COMMENT '航司/铁路局',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态:1在售 0停售',
    create_time  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_route (from_city, to_city, depart_time)
) ENGINE = InnoDB COMMENT ='班次表';

-- 舱位/座位
DROP TABLE IF EXISTS transport_seat;
CREATE TABLE transport_seat (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    transport_id BIGINT         NOT NULL COMMENT '班次ID',
    seat_type    VARCHAR(20)    NOT NULL COMMENT '舱位:经济舱/商务舱/二等座/一等座',
    price        DECIMAL(10, 2) NOT NULL COMMENT '价格',
    total_stock  INT            NOT NULL DEFAULT 0 COMMENT '总库存',
    remain_stock INT            NOT NULL DEFAULT 0 COMMENT '剩余库存',
    status       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态:1在售 0停售',
    create_time  DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_transport (transport_id)
) ENGINE = InnoDB COMMENT ='舱位/座位表';

-- ---------- 种子数据 ----------
INSERT INTO transport (id, type, code, from_city, to_city, from_station, to_station, depart_time, arrive_time, duration_min, carrier, status) VALUES
(1, 1, 'CA1234', '北京', '上海', '首都国际机场T3', '虹桥国际机场T2', '2026-08-10 08:30:00', '2026-08-10 11:00:00', 150, '中国国际航空', 1),
(2, 1, 'MU5100', '上海', '北京', '虹桥国际机场T2', '首都国际机场T2', '2026-08-10 09:00:00', '2026-08-10 11:30:00', 150, '中国东方航空', 1),
(3, 2, 'G102', '北京', '上海', '北京南站', '上海虹桥站', '2026-08-10 07:00:00', '2026-08-10 12:32:00', 332, '中国铁路', 1),
(4, 2, 'G312', '上海', '杭州', '上海虹桥站', '杭州东站', '2026-08-11 09:00:00', '2026-08-11 10:00:00', 60, '中国铁路', 1);

INSERT INTO transport_seat (id, transport_id, seat_type, price, total_stock, remain_stock, status) VALUES
(1, 1, '经济舱', 1050.00, 180, 80, 1),
(2, 1, '商务舱', 3450.00, 20, 8, 1),
(3, 2, '经济舱', 990.00, 180, 120, 1),
(4, 2, '商务舱', 3200.00, 20, 10, 1),
(5, 3, '二等座', 553.00, 1000, 420, 1),
(6, 3, '一等座', 933.00, 200, 90, 1),
(7, 3, '商务座', 1748.00, 100, 30, 1),
(8, 4, '二等座', 73.00, 1000, 600, 1),
(9, 4, '一等座', 121.00, 200, 150, 1);
