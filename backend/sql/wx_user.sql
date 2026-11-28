-- 微信小程序用户。已导入 ry_20261117.sql 的库单独执行本脚本。

drop table if exists sys_wx_user;
create table sys_wx_user (
  user_id           bigint(20)      not null auto_increment    comment '用户ID',
  openid            varchar(64)     not null                   comment '小程序openid',
  unionid           varchar(64)     default null               comment '开放平台unionid',
  nick_name         varchar(64)     default ''                 comment '昵称',
  avatar            varchar(255)    default ''                 comment '头像地址',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  login_ip          varchar(128)    default ''                 comment '最后登录IP',
  login_date        datetime                                   comment '最后登录时间',
  create_time       datetime                                   comment '创建时间',
  update_time       datetime                                   comment '更新时间',
  primary key (user_id),
  unique key uk_sys_wx_user_openid (openid),
  unique key uk_sys_wx_user_unionid (unionid)
) engine=innodb comment = '微信小程序用户';
