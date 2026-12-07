USE `sst`;

CREATE TABLE IF NOT EXISTS biz_combo (
    combo_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
    merchant_id BIGINT NOT NULL COMMENT '商户ID，外键关联 biz_merchant',
    combo_name VARCHAR(64) NOT NULL COMMENT '套餐名称',
    image_url VARCHAR(512) DEFAULT NULL COMMENT '封面图片地址',
    description VARCHAR(512) DEFAULT NULL COMMENT '套餐简介',
    discount_amount_cent INT UNSIGNED DEFAULT NULL COMMENT '固定减免金额，单位分',
    discount_rate_bps SMALLINT UNSIGNED DEFAULT NULL COMMENT '实付比例，8500表示8.5折',
    is_on_sale TINYINT NOT NULL DEFAULT 0 COMMENT '是否上架',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL COMMENT '后台内部备注',
    PRIMARY KEY (combo_id),
    KEY idx_biz_combo_merchant (merchant_id),
    CONSTRAINT fk_biz_combo_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐';

CREATE TABLE IF NOT EXISTS biz_combo_group (
    group_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '组合ID',
    combo_id BIGINT NOT NULL COMMENT '套餐ID，外键关联 biz_combo',
    group_name VARCHAR(64) NOT NULL COMMENT '组合名称',
    pick_count INT UNSIGNED DEFAULT NULL COMMENT '必须选的总份数，NULL表示全选',
    allow_repeat TINYINT NOT NULL DEFAULT 0 COMMENT '是否允许重复选择同一道菜',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id),
    KEY idx_biz_combo_group_combo (combo_id),
    CONSTRAINT fk_biz_combo_group_combo FOREIGN KEY (combo_id) REFERENCES biz_combo (combo_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐组合';

CREATE TABLE IF NOT EXISTS biz_combo_group_item (
    group_id BIGINT NOT NULL COMMENT '组合ID，外键关联 biz_combo_group',
    dish_id BIGINT NOT NULL COMMENT '菜品ID，外键关联 biz_dish',
    is_required TINYINT NOT NULL DEFAULT 0 COMMENT '是否必选1份',
    rule_config JSON NULL COMMENT '预留的单项规则配置',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    PRIMARY KEY (group_id, dish_id),
    KEY idx_biz_combo_group_item_dish (dish_id),
    CONSTRAINT fk_biz_combo_group_item_group FOREIGN KEY (group_id) REFERENCES biz_combo_group (group_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_biz_combo_group_item_dish FOREIGN KEY (dish_id) REFERENCES biz_dish (dish_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐组合菜品';
