USE `sst`;

CREATE TABLE IF NOT EXISTS biz_dish_category (
    category_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜品分类ID',
    merchant_id BIGINT NOT NULL COMMENT '商户ID，外键关联 biz_merchant',
    category_name VARCHAR(64) NOT NULL COMMENT '分类名称',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，数值越小越靠前',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (category_id),
    UNIQUE KEY uk_biz_dish_category_merchant_name (merchant_id, category_name),
    UNIQUE KEY uk_biz_dish_category_merchant_category (merchant_id, category_id),
    CONSTRAINT fk_biz_dish_category_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类';
