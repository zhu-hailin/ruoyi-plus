USE `sst`;

CREATE TABLE IF NOT EXISTS biz_order_item (
    order_item_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID，外键关联 biz_order',
    parent_item_id BIGINT DEFAULT NULL COMMENT '父明细ID，仅套餐子菜填写',
    item_type TINYINT UNSIGNED NOT NULL COMMENT '类型（1菜品，2套餐）',
    dish_id BIGINT DEFAULT NULL COMMENT '原菜品ID',
    combo_id BIGINT DEFAULT NULL COMMENT '原套餐ID',
    combo_group_id BIGINT DEFAULT NULL COMMENT '原套餐组合ID，仅子菜填写',
    combo_group_name VARCHAR(64) DEFAULT NULL COMMENT '下单时的组合名称',
    item_name VARCHAR(64) NOT NULL COMMENT '下单时的菜品或套餐名称',
    image_url VARCHAR(512) DEFAULT NULL COMMENT '下单时的封面地址',
    spec_id BIGINT DEFAULT NULL COMMENT '原菜品规格ID',
    spec_name VARCHAR(64) DEFAULT NULL COMMENT '下单时的规格名称',
    spec_extra_price_cent INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '每份规格加价，单位分',
    flavor_text TEXT NULL COMMENT '已选口味的文字快照',
    quantity INT UNSIGNED NOT NULL COMMENT '本行实际份数',
    unit_price_cent INT UNSIGNED NOT NULL COMMENT '单份优惠前价格，含规格加价，单位分',
    discount_amount_cent INT UNSIGNED DEFAULT NULL COMMENT '本行优惠，单位分，套餐子菜为空',
    payable_amount_cent INT UNSIGNED DEFAULT NULL COMMENT '本行优惠后商品应付，单位分，套餐子菜为空',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (order_item_id),
    KEY idx_biz_order_item_order_parent (order_id, parent_item_id),
    KEY idx_biz_order_item_dish (dish_id),
    CONSTRAINT fk_biz_order_item_order FOREIGN KEY (order_id) REFERENCES biz_order (order_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';
