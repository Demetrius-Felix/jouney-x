-- =====================================================
-- 行迹(JX) 订单库 jx_order
-- =====================================================
CREATE DATABASE IF NOT EXISTS jx_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jx_order;

-- 订单(统一订单模型:门票/酒店/交通)
DROP TABLE IF EXISTS jx_order;
CREATE TABLE jx_order (
    id            BIGINT PRIMARY KEY COMMENT '订单ID(雪花ID)',
    order_no      VARCHAR(32)    NOT NULL COMMENT '订单号',
    user_id       BIGINT         NOT NULL COMMENT '下单用户ID',
    type          TINYINT        NOT NULL COMMENT '类型:1门票 2酒店 3交通',
    supplier_id   BIGINT         NOT NULL COMMENT '供应方ID(景点/酒店/班次)',
    supplier_name VARCHAR(100)   DEFAULT NULL COMMENT '供应方名称快照',
    title         VARCHAR(200)   DEFAULT NULL COMMENT '订单标题快照',
    total_amount  DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '订单总额',
    pay_amount    DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '应付金额',
    status        TINYINT        NOT NULL DEFAULT 1 COMMENT '状态:1待支付 2已支付 3已完成 4已取消 5已退款',
    contact_name  VARCHAR(50)    DEFAULT NULL COMMENT '联系人',
    contact_phone VARCHAR(20)    DEFAULT NULL COMMENT '联系电话',
    pay_time      DATETIME       DEFAULT NULL COMMENT '支付时间',
    finish_time   DATETIME       DEFAULT NULL COMMENT '完成时间',
    cancel_time   DATETIME       DEFAULT NULL COMMENT '取消/退款时间',
    remark        VARCHAR(255)   DEFAULT NULL COMMENT '备注',
    create_time   DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_status_time (status, create_time),
    KEY idx_supplier (type, supplier_id)
) ENGINE = InnoDB COMMENT ='订单表';

-- 订单明细
DROP TABLE IF EXISTS jx_order_detail;
CREATE TABLE jx_order_detail (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT         NOT NULL COMMENT '订单ID',
    sku_id      BIGINT         NOT NULL COMMENT 'SKU ID(门票/房型/座位)',
    sku_name    VARCHAR(100)   NOT NULL COMMENT 'SKU名称快照',
    sku_price   DECIMAL(10, 2) NOT NULL COMMENT '单价快照',
    quantity    INT            NOT NULL DEFAULT 1 COMMENT '数量',
    sub_total   DECIMAL(10, 2) NOT NULL COMMENT '小计',
    use_date    DATE           DEFAULT NULL COMMENT '使用日期(入住日/出行日)',
    create_time DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_order (order_id)
) ENGINE = InnoDB COMMENT ='订单明细表';
