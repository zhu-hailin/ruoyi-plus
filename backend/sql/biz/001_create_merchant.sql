USE `sst`;

CREATE TABLE IF NOT EXISTS biz_merchant (
    merchant_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '商户ID',
    appid VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '微信小程序AppID',
    stall_name VARCHAR(64) NOT NULL COMMENT '摊位名称',
    is_open TINYINT NOT NULL DEFAULT 0 COMMENT '是否营业（0否，1是）',
    dine_in_enabled TINYINT NOT NULL DEFAULT 0 COMMENT '是否开通堂食（0否，1是）',
    takeout_enabled TINYINT NOT NULL DEFAULT 0 COMMENT '是否开通外卖（0否，1是）',
    dine_in_auto_accept TINYINT NOT NULL DEFAULT 0 COMMENT '堂食自动接单（0否，1是）',
    takeout_auto_accept TINYINT NOT NULL DEFAULT 0 COMMENT '外卖自动接单（0否，1是）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL COMMENT '后台内部备注',
    PRIMARY KEY (merchant_id),
    UNIQUE KEY uk_biz_merchant_appid (appid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户摊位';

-- sys_user_id 为逻辑关联。开通商户时在同一事务写入绑定。
CREATE TABLE IF NOT EXISTS biz_merchant_admin (
    merchant_id BIGINT NOT NULL COMMENT '商户ID',
    sys_user_id BIGINT NOT NULL COMMENT '若依后台用户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (merchant_id),
    KEY idx_biz_merchant_admin_user (sys_user_id),
    CONSTRAINT fk_biz_merchant_admin_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户与后台账号绑定';
