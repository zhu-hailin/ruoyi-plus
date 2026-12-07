-- 微信支付订单、退款和通知幂等。仅用于新库按需初始化。
-- 已有支付表的库执行 ../migrations/011_link_wx_pay_order_to_biz_order.sql。
-- biz_order_id、wx_user_id、out_trade_no 用于逻辑关联。

drop table if exists wx_pay_order;
create table wx_pay_order (
  order_id          bigint(20)      not null auto_increment    comment '订单ID',
  biz_order_id      bigint          default null               comment '业务订单ID，逻辑关联 biz_order.order_id',
  out_trade_no      varchar(32)     not null                   comment '商户订单号',
  transaction_id    varchar(32)     default null               comment '微信支付订单号',
  wx_user_id        bigint(20)      not null                   comment '小程序用户ID',
  openid            varchar(64)     not null                   comment '付款人openid',
  description       varchar(127)    not null                   comment '商品描述',
  amount_total      int(11)         not null                   comment '订单金额，单位分',
  payer_total       int(11)         default null               comment '用户支付金额，单位分',
  refunded_amount   int(11)         not null default 0         comment '已占用的退款金额，单位分',
  currency          varchar(16)     not null default 'CNY'     comment '币种',
  trade_state       varchar(32)     not null                   comment '交易状态',
  prepay_id         varchar(64)     default null               comment '预支付标识',
  attach            varchar(128)    default null               comment '附加数据',
  notify_id         varchar(64)     default null               comment '最近一次支付通知ID',
  success_time      datetime                                   comment '支付成功时间',
  create_time       datetime                                   comment '创建时间',
  update_time       datetime                                   comment '更新时间',
  primary key (order_id),
  unique key uk_wx_pay_order_out_trade_no (out_trade_no),
  unique key uk_wx_pay_order_transaction_id (transaction_id),
  key idx_wx_pay_order_biz_order_id (biz_order_id)
) engine=innodb comment = '微信支付订单';

drop table if exists wx_pay_refund;
create table wx_pay_refund (
  id                bigint(20)      not null auto_increment    comment '退款记录ID',
  out_refund_no     varchar(64)     not null                   comment '商户退款单号',
  out_trade_no      varchar(32)     not null                   comment '商户订单号',
  wx_refund_id      varchar(32)     default null               comment '微信退款单号',
  transaction_id    varchar(32)     default null               comment '微信支付订单号',
  reason            varchar(80)     default null               comment '退款原因',
  refund_amount     int(11)         not null                   comment '退款金额，单位分',
  total_amount      int(11)         not null                   comment '原订单金额，单位分',
  status            varchar(32)     not null                   comment '退款状态',
  notify_id         varchar(64)     default null               comment '最近一次退款通知ID',
  success_time      datetime                                   comment '退款成功时间',
  create_time       datetime                                   comment '创建时间',
  update_time       datetime                                   comment '更新时间',
  primary key (id),
  unique key uk_wx_pay_refund_out_refund_no (out_refund_no),
  key idx_wx_pay_refund_out_trade_no (out_trade_no)
) engine=innodb comment = '微信支付退款';

drop table if exists wx_pay_notify;
create table wx_pay_notify (
  notify_id         varchar(64)     not null                   comment '微信通知ID',
  event_type        varchar(64)     default null               comment '通知类型',
  out_trade_no      varchar(32)     default null               comment '商户订单号',
  create_time       datetime                                   comment '创建时间',
  primary key (notify_id)
) engine=innodb comment = '微信支付通知';
