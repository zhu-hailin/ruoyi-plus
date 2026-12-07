USE `sst`;

CREATE TABLE IF NOT EXISTS biz_user_address (
    address_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '收货地址ID',
    merchant_id BIGINT NOT NULL COMMENT '所属商户ID',
    wx_user_id BIGINT NOT NULL COMMENT '地址所属用户，逻辑关联 sys_wx_user.user_id',
    recipient_name VARCHAR(64) NOT NULL COMMENT '收货人姓名',
    phone VARCHAR(32) NOT NULL COMMENT '收货电话',
    address VARCHAR(255) NOT NULL COMMENT '位置地址，如街道、小区或交接点',
    address_detail VARCHAR(255) DEFAULT NULL COMMENT '补充地址，如楼栋和门牌',
    latitude DECIMAL(9,6) DEFAULT NULL COMMENT 'GCJ-02 纬度',
    longitude DECIMAL(9,6) DEFAULT NULL COMMENT 'GCJ-02 经度',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '默认地址（0否，1是）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (address_id),
    KEY idx_biz_user_address_merchant_user (merchant_id, wx_user_id),
    UNIQUE KEY uk_biz_user_address_default (
        merchant_id, wx_user_id, (CASE WHEN is_default = 1 THEN 1 ELSE NULL END)
    ),
    CONSTRAINT fk_biz_user_address_merchant
        FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_biz_user_address_default CHECK (is_default IN (0, 1)),
    CONSTRAINT chk_biz_user_address_coordinates CHECK (
        (latitude IS NULL AND longitude IS NULL)
        OR (
            latitude IS NOT NULL AND longitude IS NOT NULL
            AND latitude BETWEEN -90 AND 90
            AND longitude BETWEEN -180 AND 180
        )
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户顾客收货地址';
