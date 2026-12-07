USE `sst`;

CREATE TABLE IF NOT EXISTS biz_cart_item (
    cart_item_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车明细ID',
    merchant_id BIGINT NOT NULL COMMENT '所属商户ID',
    wx_user_id BIGINT NOT NULL COMMENT '所属顾客，逻辑关联 sys_wx_user.user_id',
    order_type TINYINT UNSIGNED NOT NULL COMMENT '购物车类型（1堂食，2外卖）',
    item_type TINYINT UNSIGNED NOT NULL COMMENT '商品类型（1菜品，2套餐）',
    dish_id BIGINT DEFAULT NULL COMMENT '菜品ID，仅菜品行填写',
    combo_id BIGINT DEFAULT NULL COMMENT '套餐ID，仅套餐行填写',
    spec_id BIGINT DEFAULT NULL COMMENT '菜品规格ID，无规格或套餐行时为空',
    selected_options JSON NOT NULL COMMENT '所选口味或套餐组合选项',
    selection_key BINARY(32) NOT NULL COMMENT '商品和所选配置的SHA-256（二进制）',
    quantity INT UNSIGNED NOT NULL COMMENT '菜品或整份套餐的购买数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (cart_item_id),
    UNIQUE KEY uk_biz_cart_item_selection (merchant_id, wx_user_id, order_type, selection_key),
    CONSTRAINT fk_biz_cart_item_merchant
        FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_biz_cart_item_order_type CHECK (order_type IN (1, 2)),
    CONSTRAINT chk_biz_cart_item_product CHECK (
        (item_type = 1 AND dish_id IS NOT NULL AND combo_id IS NULL)
        OR (item_type = 2 AND combo_id IS NOT NULL AND dish_id IS NULL AND spec_id IS NULL)
    ),
    CONSTRAINT chk_biz_cart_item_options CHECK (JSON_TYPE(selected_options) = 'OBJECT'),
    CONSTRAINT chk_biz_cart_item_quantity CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车明细';
