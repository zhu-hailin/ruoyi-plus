USE `sst`;

CREATE TABLE IF NOT EXISTS sys_wx_user_identity (
    appid VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '微信小程序AppID',
    openid VARCHAR(128) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '用户在该小程序下的OpenID',
    wx_user_id BIGINT NOT NULL COMMENT '平台微信用户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (appid, openid),
    UNIQUE KEY uk_sys_wx_user_identity_user_app (wx_user_id, appid),
    CONSTRAINT fk_sys_wx_user_identity_user
        FOREIGN KEY (wx_user_id) REFERENCES sys_wx_user (user_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信用户身份映射';
