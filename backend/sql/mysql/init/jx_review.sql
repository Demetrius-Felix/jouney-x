-- =====================================================
-- 行迹(JX) 收藏评价库 jx_review
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_review DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_review;

-- 收藏
DROP TABLE IF EXISTS favorite;
CREATE TABLE favorite (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL COMMENT '用户ID',
    target_type TINYINT      NOT NULL COMMENT '目标类型:1景点 2酒店',
    target_id   BIGINT       NOT NULL COMMENT '目标ID',
    target_name VARCHAR(100) DEFAULT NULL COMMENT '名称快照',
    cover_image VARCHAR(500) DEFAULT NULL COMMENT '封面图快照',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_user_target (user_id, target_type, target_id),
    KEY idx_target (target_type, target_id)
) ENGINE = InnoDB COMMENT ='收藏表';

-- 评价
DROP TABLE IF EXISTS review;
CREATE TABLE review (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT       NOT NULL COMMENT '用户ID',
    user_nickname VARCHAR(50) DEFAULT NULL COMMENT '用户昵称快照',
    user_avatar  VARCHAR(500) DEFAULT NULL COMMENT '用户头像快照',
    target_type  TINYINT      NOT NULL COMMENT '目标类型:1景点 2酒店',
    target_id    BIGINT       NOT NULL COMMENT '目标ID',
    target_name  VARCHAR(100) DEFAULT NULL COMMENT '目标名称快照',
    rating       TINYINT      NOT NULL COMMENT '评分:1-5',
    content      VARCHAR(2000) NOT NULL COMMENT '评价内容',
    images       VARCHAR(2000) DEFAULT NULL COMMENT '图片(逗号分隔)',
    like_count   INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1显示 0隐藏',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_target (target_type, target_id),
    KEY idx_user (user_id)
) ENGINE = InnoDB COMMENT ='评价表';

-- 评价点赞
DROP TABLE IF EXISTS review_like;
CREATE TABLE review_like (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    review_id   BIGINT   NOT NULL COMMENT '评价ID',
    user_id     BIGINT   NOT NULL COMMENT '用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    UNIQUE KEY uk_review_user (review_id, user_id)
) ENGINE = InnoDB COMMENT ='评价点赞表';

-- ---------- 种子数据 ----------
INSERT INTO favorite (user_id, target_type, target_id, target_name, cover_image) VALUES
(1, 1, 1, '故宫博物院', 'https://cdn.example.com/attraction/gugong.jpg'),
(1, 1, 3, '杭州西湖风景名胜区', 'https://cdn.example.com/attraction/xihu.jpg'),
(1, 2, 2, '杭州西湖国宾馆', 'https://cdn.example.com/hotel/hangzhou-guesthouse.jpg');

INSERT INTO review (id, user_id, user_nickname, user_avatar, target_type, target_id, target_name, rating, content, images, like_count, status) VALUES
(1, 1, '旅行者小王', 'https://cdn.example.com/avatar/1.png', 1, 1, '故宫博物院', 5, '非常震撼！建议提前预约，早上去人少，租个讲解器体验更好。', 'https://cdn.example.com/review/1-1.jpg,https://cdn.example.com/review/1-2.jpg', 12, 1),
(2, 1, '旅行者小王', 'https://cdn.example.com/avatar/1.png', 1, 3, '杭州西湖风景名胜区', 5, '西湖十景名不虚传，游船全程非常惬意，推荐傍晚时段。', NULL, 8, 1),
(3, 1, '旅行者小王', 'https://cdn.example.com/avatar/1.png', 2, 2, '杭州西湖国宾馆', 5, '园林式的酒店，湖景房推开窗就是西湖，服务也很到位。', 'https://cdn.example.com/review/3-1.jpg', 20, 1);

INSERT INTO review_like (review_id, user_id) VALUES (1, 1);
