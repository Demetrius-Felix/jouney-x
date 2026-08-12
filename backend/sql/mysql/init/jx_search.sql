-- =====================================================
-- 行迹(JX) 搜索库 jx_search
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_search DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_search;

-- 搜索索引文档(由搜索服务从各业务服务同步而来, 可平滑迁移至 Elasticsearch)
DROP TABLE IF EXISTS search_doc;
CREATE TABLE search_doc (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    doc_type     TINYINT        NOT NULL COMMENT '类型:1景点 2酒店 3交通',
    ref_id       BIGINT         NOT NULL COMMENT '业务ID',
    title        VARCHAR(200)   NOT NULL COMMENT '标题',
    sub_title    VARCHAR(500)   DEFAULT NULL COMMENT '副标题',
    city         VARCHAR(50)    DEFAULT NULL COMMENT '城市',
    cover_image  VARCHAR(500)   DEFAULT NULL COMMENT '封面图',
    price        DECIMAL(10, 2) DEFAULT NULL COMMENT '最低价',
    score        DECIMAL(2, 1)  DEFAULT 0 COMMENT '评分',
    review_count INT            DEFAULT 0 COMMENT '评价数',
    tags         VARCHAR(500)   DEFAULT NULL COMMENT '标签',
    status       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态:1可搜索 0下架',
    update_time  DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '同步时间',
    UNIQUE KEY uk_type_ref (doc_type, ref_id),
    KEY idx_title (title),
    KEY idx_city (city),
    KEY idx_score (score)
) ENGINE = InnoDB COMMENT ='搜索索引表';

-- 热搜词
DROP TABLE IF EXISTS search_hot_word;
CREATE TABLE search_hot_word (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    word         VARCHAR(50) NOT NULL COMMENT '热搜词',
    search_count INT         NOT NULL DEFAULT 1 COMMENT '搜索次数',
    update_time  DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_word (word)
) ENGINE = InnoDB COMMENT ='热搜词表';

-- 搜索历史
DROP TABLE IF EXISTS search_history;
CREATE TABLE search_history (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL COMMENT '用户ID',
    word        VARCHAR(50) NOT NULL COMMENT '搜索词',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
    KEY idx_user (user_id, create_time)
) ENGINE = InnoDB COMMENT ='搜索历史表';

-- ---------- 种子数据 ----------
INSERT INTO search_doc (doc_type, ref_id, title, sub_title, city, cover_image, price, score, review_count, tags, status) VALUES
(1, 1, '故宫博物院', '北京 · 5A · 人文古迹', '北京', 'https://cdn.example.com/attraction/gugong.jpg', 20.00, 4.9, 12800, '5A,人文古迹', 1),
(1, 2, '颐和园', '北京 · 5A · 人文古迹', '北京', 'https://cdn.example.com/attraction/yiheyuan.jpg', 30.00, 4.8, 9600, '5A,人文古迹', 1),
(1, 3, '杭州西湖风景名胜区', '杭州 · 5A · 自然风光', '杭州', 'https://cdn.example.com/attraction/xihu.jpg', 120.00, 4.9, 15200, '5A,自然风光', 1),
(1, 4, '张家界武陵源风景名胜区', '张家界 · 5A · 自然风光', '张家界', 'https://cdn.example.com/attraction/wulingyuan.jpg', 225.00, 4.9, 8800, '5A,自然风光', 1),
(1, 5, '上海迪士尼度假区', '上海 · 5A · 主题乐园', '上海', 'https://cdn.example.com/attraction/disney.jpg', 475.00, 4.8, 21000, '5A,主题乐园', 1),
(1, 6, '广州长隆野生动物世界', '广州 · 5A · 动植物园', '广州', 'https://cdn.example.com/attraction/changlong.jpg', 300.00, 4.7, 7300, '5A,动植物园', 1),
(1, 7, '成都大熊猫繁育研究基地', '成都 · 4A · 动植物园', '成都', 'https://cdn.example.com/attraction/panda.jpg', 55.00, 4.9, 11200, '4A,动植物园', 1),
(1, 8, '秦始皇兵马俑博物馆', '西安 · 5A · 人文古迹', '西安', 'https://cdn.example.com/attraction/bingmayong.jpg', 120.00, 4.8, 9400, '5A,人文古迹', 1),
(2, 1, '北京金隅喜来登大酒店', '北京 东城区 · 五星', '北京', 'https://cdn.example.com/hotel/beijing-sheraton.jpg', 899.00, 4.8, 3200, '五星', 1),
(2, 2, '杭州西湖国宾馆', '杭州 西湖区 · 五星', '杭州', 'https://cdn.example.com/hotel/hangzhou-guesthouse.jpg', 1580.00, 4.9, 2100, '五星', 1),
(2, 3, '成都锦江宾馆', '成都 锦江区 · 四星', '成都', 'https://cdn.example.com/hotel/chengdu-jinjiang.jpg', 499.00, 4.6, 1800, '四星', 1),
(2, 4, '上海外滩华尔道夫酒店', '上海 黄浦区 · 五星', '上海', 'https://cdn.example.com/hotel/shanghai-waldorf.jpg', 2680.00, 4.9, 2600, '五星', 1),
(3, 1, 'CA1234 北京→上海', '中国国际航空 · 08:30起飞', '北京', NULL, 1050.00, 0, 0, '航班', 1),
(3, 2, 'MU5100 上海→北京', '中国东方航空 · 09:00起飞', '上海', NULL, 990.00, 0, 0, '航班', 1),
(3, 3, 'G102 北京→上海', '中国铁路 · 07:00出发', '北京', NULL, 553.00, 0, 0, '火车', 1),
(3, 4, 'G312 上海→杭州', '中国铁路 · 09:00出发', '上海', NULL, 73.00, 0, 0, '火车', 1);

INSERT INTO search_hot_word (word, search_count) VALUES
('故宫', 1200), ('上海迪士尼', 980), ('西湖', 860), ('大熊猫基地', 720), ('兵马俑', 640),
('北京酒店', 580), ('杭州', 520), ('张家界', 480), ('长隆', 350), ('颐和园', 320);

INSERT INTO search_history (user_id, word) VALUES
(1, '故宫'), (1, '西湖');
