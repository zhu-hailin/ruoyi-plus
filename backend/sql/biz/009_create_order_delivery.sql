USE `sst`;

CREATE TABLE IF NOT EXISTS biz_order_delivery (
    order_id BIGINT NOT NULL COMMENT '业务订单ID，一单最多一条配送记录',
    delivery_type TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '配送方式（1商家自配送，2外包配送）',
    courier_name VARCHAR(64) DEFAULT NULL COMMENT '实际配送人姓名',
    courier_phone VARCHAR(32) DEFAULT NULL COMMENT '实际配送人联系电话',
    provider_name VARCHAR(128) DEFAULT NULL COMMENT '外包承运方名称',
    provider_order_no VARCHAR(128) DEFAULT NULL COMMENT '外部运单号',
    start_time DATETIME NOT NULL COMMENT '商家开始配送时间',
    delivered_time DATETIME DEFAULT NULL COMMENT '商家确认送达时间',
    proof_image_key VARCHAR(512) DEFAULT NULL COMMENT '送达照片的私有存储对象键',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (order_id),
    CONSTRAINT fk_biz_order_delivery_order
        FOREIGN KEY (order_id) REFERENCES biz_order (order_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_biz_order_delivery_provider CHECK (
        (delivery_type = 1 AND provider_name IS NULL AND provider_order_no IS NULL)
        OR (delivery_type = 2 AND provider_name IS NOT NULL AND CHAR_LENGTH(TRIM(provider_name)) > 0)
    ),
    CONSTRAINT chk_biz_order_delivery_time CHECK (
        delivered_time IS NULL OR delivered_time >= start_time
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单配送';
