USE `sst`;

CREATE TABLE IF NOT EXISTS biz_dish (
    dish_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜品ID',
    merchant_id BIGINT NOT NULL COMMENT '商户ID，外键关联 biz_merchant',
    category_id BIGINT DEFAULT NULL COMMENT '本商户分类ID，NULL表示无分类',
    dish_name VARCHAR(64) NOT NULL COMMENT '菜品名称',
    image_url VARCHAR(512) DEFAULT NULL COMMENT '封面图片地址',
    description VARCHAR(512) DEFAULT NULL COMMENT '菜品简介',
    base_price_cent INT UNSIGNED NOT NULL COMMENT '起售价，单位分',
    stock INT UNSIGNED DEFAULT NULL COMMENT '无规格菜品库存，NULL表示不计库存',
    flavors JSON NULL COMMENT '口味选项',
    dine_in_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否支持堂食',
    takeout_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否支持外卖',
    is_on_sale TINYINT NOT NULL DEFAULT 0 COMMENT '是否上架',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，数值越小越靠前',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL COMMENT '后台内部备注',
    PRIMARY KEY (dish_id),
    KEY idx_biz_dish_merchant_category (merchant_id, category_id),
    CONSTRAINT fk_biz_dish_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_biz_dish_merchant_category FOREIGN KEY (merchant_id, category_id) REFERENCES biz_dish_category (merchant_id, category_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品';

CREATE TABLE IF NOT EXISTS biz_dish_spec (
    spec_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '规格ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID，外键关联 biz_dish',
    spec_name VARCHAR(64) NOT NULL COMMENT '规格名称',
    extra_price_cent INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '规格加价，单位分',
    stock INT UNSIGNED DEFAULT NULL COMMENT '规格库存，NULL表示不计库存',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (spec_id),
    UNIQUE KEY uk_biz_dish_spec_dish_name (dish_id, spec_name),
    CONSTRAINT fk_biz_dish_spec_dish FOREIGN KEY (dish_id) REFERENCES biz_dish (dish_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品规格';
