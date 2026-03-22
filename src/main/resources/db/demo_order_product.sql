-- 客服演示：订单 / 商品表及示例数据（在目标库执行一次）

CREATE TABLE IF NOT EXISTS demo_order (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64)  NOT NULL COMMENT '订单号',
    status          VARCHAR(32)  NOT NULL,
    logistics       VARCHAR(128) DEFAULT NULL,
    remark          VARCHAR(512) DEFAULT NULL,
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS demo_product (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_name    VARCHAR(128) NOT NULL,
    price_yuan      DECIMAL(10, 2) NOT NULL,
    stock_status    VARCHAR(32)  NOT NULL,
    promotion       VARCHAR(255) DEFAULT NULL,
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_name (product_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO demo_order (order_no, status, logistics, remark) VALUES
('JD001', '已发货', '京东物流', '预计明天送达'),
('JD002', '已签收', '京东物流', '已完成'),
('JD003', '待发货', '—', '预计后天发出'),
('JD004', '退款中', '—', '预计3个工作日到账')
ON DUPLICATE KEY UPDATE order_no = VALUES(order_no);

INSERT INTO demo_product (product_name, price_yuan, stock_status, promotion) VALUES
('iPhone16', 6999.00, '有货', '满1000减100'),
('小米15', 3999.00, '有货', '赠耳机'),
('MacBook Pro', 14999.00, '缺货', '预约中')
ON DUPLICATE KEY UPDATE product_name = VALUES(product_name);
