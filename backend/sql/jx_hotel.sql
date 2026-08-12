-- =====================================================
-- 行迹(JX) 酒店库 jx_hotel
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_hotel DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_hotel;

-- 酒店
DROP TABLE IF EXISTS hotel;
CREATE TABLE hotel (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100)   NOT NULL COMMENT '酒店名称',
    city         VARCHAR(50)    NOT NULL COMMENT '所在城市',
    district     VARCHAR(50)    DEFAULT NULL COMMENT '所在区县',
    address      VARCHAR(200)   DEFAULT NULL COMMENT '详细地址',
    longitude    DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
    latitude     DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
    star_level   TINYINT        NOT NULL DEFAULT 4 COMMENT '星级:3-5',
    phone        VARCHAR(20)    DEFAULT NULL COMMENT '联系电话',
    cover_image  VARCHAR(500)   DEFAULT NULL COMMENT '封面图',
    images       VARCHAR(2000)  DEFAULT NULL COMMENT '图集',
    description  VARCHAR(2000)  DEFAULT NULL COMMENT '酒店简介',
    facilities   VARCHAR(500)   DEFAULT NULL COMMENT '设施服务(逗号分隔)',
    score        DECIMAL(2, 1)  DEFAULT 5.0 COMMENT '评分',
    review_count INT            DEFAULT 0 COMMENT '评价数',
    status       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态:1营业 0停业',
    create_time  DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_city (city),
    KEY idx_score (score)
) ENGINE = InnoDB COMMENT ='酒店表';

-- 房型
DROP TABLE IF EXISTS hotel_room_type;
CREATE TABLE hotel_room_type (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    hotel_id    BIGINT         NOT NULL COMMENT '酒店ID',
    name        VARCHAR(100)   NOT NULL COMMENT '房型名称',
    bed_type    VARCHAR(20)    DEFAULT NULL COMMENT '床型:大床/双床',
    area        INT            DEFAULT NULL COMMENT '面积(㎡)',
    capacity    INT            NOT NULL DEFAULT 2 COMMENT '可住人数',
    price       DECIMAL(10, 2) NOT NULL COMMENT '挂牌价',
    breakfast   VARCHAR(50)    DEFAULT NULL COMMENT '早餐:含早/无早',
    windows     TINYINT        DEFAULT 1 COMMENT '是否有窗:1是 0否',
    stock       INT            NOT NULL DEFAULT 0 COMMENT '总房间数',
    status      TINYINT        NOT NULL DEFAULT 1 COMMENT '状态:1在售 0停售',
    create_time DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_hotel (hotel_id)
) ENGINE = InnoDB COMMENT ='酒店房型表';

-- 房态库存(按日期)
DROP TABLE IF EXISTS hotel_room_inventory;
CREATE TABLE hotel_room_inventory (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_type_id  BIGINT      NOT NULL COMMENT '房型ID',
    business_date DATE        NOT NULL COMMENT '营业日期',
    stock         INT         NOT NULL COMMENT '当日可售房间数',
    booked        INT         NOT NULL DEFAULT 0 COMMENT '当日已订房间数',
    create_time   DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_room_date (room_type_id, business_date)
) ENGINE = InnoDB COMMENT ='房态库存表';

-- ---------- 种子数据 ----------
INSERT INTO hotel (id, name, city, district, address, star_level, phone, cover_image, description, facilities, score, review_count, status) VALUES
(1, '北京金隅喜来登大酒店', '北京', '东城区', '北京市东城区北三环东路36号', 5, '010-68126688', 'https://cdn.example.com/hotel/beijing-sheraton.jpg', '地处北京东三环，毗邻雍和宫，商务与休闲兼得。', '免费WiFi,健身中心,室内泳池,行政酒廊', 4.8, 3200, 1),
(2, '杭州西湖国宾馆', '杭州', '西湖区', '浙江省杭州市西湖区杨公堤18号', 5, '0571-87979888', 'https://cdn.example.com/hotel/hangzhou-guesthouse.jpg', '坐落于西子湖畔，独享湖景园林，国宾级服务。', '湖景房,园林景观,专属码头,健身房', 4.9, 2100, 1),
(3, '成都锦江宾馆', '成都', '锦江区', '四川省成都市锦江区人民南路二段80号', 4, '028-85506666', 'https://cdn.example.com/hotel/chengdu-jinjiang.jpg', '位于成都市中心天府广场旁，交通便利，设施齐全。', '免费WiFi,中西餐厅,会议室,停车场', 4.6, 1800, 1),
(4, '上海外滩华尔道夫酒店', '上海', '黄浦区', '上海市黄浦区中山东一路2号', 5, '021-63229988', 'https://cdn.example.com/hotel/shanghai-waldorf.jpg', '百年传奇酒店，坐拥外滩一线江景，尽享奢华体验。', '江景房,水疗中心,米其林餐厅,行政酒廊', 4.9, 2600, 1);

INSERT INTO hotel_room_type (id, hotel_id, name, bed_type, area, capacity, price, breakfast, windows, stock, status) VALUES
(1, 1, '豪华大床房', '大床', 42, 2, 899.00, '含双早', 1, 40, 1),
(2, 1, '行政双床房', '双床', 46, 2, 1099.00, '含双早', 1, 30, 1),
(3, 1, '行政套房', '大床', 72, 2, 1899.00, '含双早', 1, 10, 1),
(4, 2, '湖景大床房', '大床', 50, 2, 1580.00, '含双早', 1, 25, 1),
(5, 2, '庭院双床房', '双床', 55, 2, 1780.00, '含双早', 1, 15, 1),
(6, 3, '标准双床房', '双床', 28, 2, 499.00, '无早', 1, 60, 1),
(7, 3, '商务大床房', '大床', 32, 2, 599.00, '含单早', 1, 40, 1),
(8, 4, '外滩景观大床房', '大床', 45, 2, 2680.00, '含双早', 1, 20, 1),
(9, 4, '至尊江景套房', '大床', 88, 3, 5880.00, '含双早', 1, 6, 1);
