-- =====================================================
-- 行迹(JX) 景点库 jx_attraction
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_attraction DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_attraction;

-- 景点分类
DROP TABLE IF EXISTS attraction_category;
CREATE TABLE attraction_category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态:1启用 0停用',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB COMMENT ='景点分类表';

-- 景点
DROP TABLE IF EXISTS attraction;
CREATE TABLE attraction (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id  BIGINT        DEFAULT NULL COMMENT '分类ID',
    name         VARCHAR(100)  NOT NULL COMMENT '景点名称',
    city         VARCHAR(50)   NOT NULL COMMENT '所在城市',
    district     VARCHAR(50)   DEFAULT NULL COMMENT '所在区县',
    address      VARCHAR(200)  DEFAULT NULL COMMENT '详细地址',
    longitude    DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
    latitude     DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
    level        VARCHAR(20)   DEFAULT NULL COMMENT '景区等级:5A/4A等',
    summary      VARCHAR(2000) DEFAULT NULL COMMENT '简介',
    detail       TEXT          DEFAULT NULL COMMENT '详细介绍',
    cover_image  VARCHAR(500)  DEFAULT NULL COMMENT '封面图',
    images       VARCHAR(2000) DEFAULT NULL COMMENT '图集(逗号分隔)',
    open_time    VARCHAR(20)   DEFAULT NULL COMMENT '开放时间',
    close_time   VARCHAR(20)   DEFAULT NULL COMMENT '闭园时间',
    avg_play_hour DECIMAL(3, 1) DEFAULT 3.0 COMMENT '建议游玩时长(小时)',
    score        DECIMAL(2, 1) DEFAULT 5.0 COMMENT '评分',
    review_count INT           DEFAULT 0 COMMENT '评价数',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态:1上架 0下架',
    create_time  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_city (city),
    KEY idx_category (category_id),
    KEY idx_score (score)
) ENGINE = InnoDB COMMENT ='景点表';

-- 门票SKU
DROP TABLE IF EXISTS attraction_sku;
CREATE TABLE attraction_sku (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    attraction_id BIGINT         NOT NULL COMMENT '景点ID',
    name          VARCHAR(100)   NOT NULL COMMENT '门票名称',
    price         DECIMAL(10, 2) NOT NULL COMMENT '价格',
    stock         INT            NOT NULL DEFAULT 0 COMMENT '库存',
    sold          INT            NOT NULL DEFAULT 0 COMMENT '已售',
    description   VARCHAR(500)   DEFAULT NULL COMMENT '票种说明',
    status        TINYINT        NOT NULL DEFAULT 1 COMMENT '状态:1上架 0下架',
    create_time   DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_attraction (attraction_id)
) ENGINE = InnoDB COMMENT ='门票SKU表';

-- ---------- 种子数据 ----------
INSERT INTO attraction_category (id, name, sort) VALUES
(1, '自然风光', 1),
(2, '人文古迹', 2),
(3, '主题乐园', 3),
(4, '动植物园', 4);

INSERT INTO attraction (id, category_id, name, city, district, address, level, summary, cover_image, open_time, close_time, avg_play_hour, score, review_count, status) VALUES
(1, 2, '故宫博物院', '北京', '东城区', '北京市东城区景山前街4号', '5A', '中国明清两代的皇家宫殿，世界文化遗产，世界现存规模最大的木质结构古建筑群。', 'https://cdn.example.com/attraction/gugong.jpg', '08:30', '17:00', 4.0, 4.9, 12800, 1),
(2, 2, '颐和园', '北京', '海淀区', '北京市海淀区新建宫门路19号', '5A', '中国现存规模最大、保存最完整的皇家园林，被誉为"皇家园林博物馆"。', 'https://cdn.example.com/attraction/yiheyuan.jpg', '06:30', '18:00', 3.5, 4.8, 9600, 1),
(3, 1, '杭州西湖风景名胜区', '杭州', '西湖区', '浙江省杭州市西湖区龙井路1号', '5A', '三面云山一面城，西湖十景闻名天下，世界文化景观遗产。', 'https://cdn.example.com/attraction/xihu.jpg', '全天', '全天', 4.0, 4.9, 15200, 1),
(4, 1, '张家界武陵源风景名胜区', '张家界', '武陵源区', '湖南省张家界市武陵源区', '5A', '世界自然遗产，三千奇峰八百秀水，阿凡达悬浮山取景地。', 'https://cdn.example.com/attraction/wulingyuan.jpg', '07:00', '18:30', 6.0, 4.9, 8800, 1),
(5, 3, '上海迪士尼度假区', '上海', '浦东新区', '上海市浦东新区川沙镇黄赵路310号', '5A', '中国内地首座迪士尼主题乐园，包含六大主题园区。', 'https://cdn.example.com/attraction/disney.jpg', '09:00', '21:00', 8.0, 4.8, 21000, 1),
(6, 3, '广州长隆野生动物世界', '广州', '番禺区', '广东省广州市番禺区汉溪大道东299号', '5A', '亚洲最大的野生动物主题公园，拥有500多种、20000余只珍奇动物。', 'https://cdn.example.com/attraction/changlong.jpg', '09:30', '18:00', 5.0, 4.7, 7300, 1),
(7, 4, '成都大熊猫繁育研究基地', '成都', '成华区', '四川省成都市成华区熊猫大道1375号', '4A', '世界著名的大熊猫迁地保护基地，可近距离观赏国宝大熊猫。', 'https://cdn.example.com/attraction/panda.jpg', '07:30', '18:00', 3.0, 4.9, 11200, 1),
(8, 2, '秦始皇兵马俑博物馆', '西安', '临潼区', '陕西省西安市临潼区秦陵北路', '5A', '世界第八大奇迹，秦始皇帝陵的陪葬坑，规模宏大、气势磅礴。', 'https://cdn.example.com/attraction/bingmayong.jpg', '08:30', '17:00', 3.5, 4.8, 9400, 1);

INSERT INTO attraction_sku (id, attraction_id, name, price, stock, sold, description, status) VALUES
(1, 1, '成人票', 60.00, 5000, 3200, '故宫博物院大门票，需实名预约', 1),
(2, 1, '学生票', 20.00, 1000, 650, '全日制大中小学生凭有效证件', 1),
(3, 2, '成人票', 30.00, 8000, 5100, '颐和园大门票', 1),
(4, 3, '西湖游船票(全程)', 120.00, 3000, 2200, '含湖心亭、三潭印月游船', 1),
(5, 4, '武陵源核心景区门票', 225.00, 2000, 1350, '含环保车，4日内有效', 1),
(6, 5, '一日票(标准票)', 475.00, 5000, 3900, '上海迪士尼度假区一日票', 1),
(7, 5, '两日票(标准票)', 850.00, 2000, 1250, '上海迪士尼度假区两日票', 1),
(8, 6, '成人票', 300.00, 4000, 2800, '长隆野生动物世界成人门票', 1),
(9, 7, '成人票', 55.00, 6000, 4700, '大熊猫基地成人门票', 1),
(10, 8, '成人票', 120.00, 4500, 3000, '兵马俑博物馆门票', 1);
