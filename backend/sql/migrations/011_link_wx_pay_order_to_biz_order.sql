-- 存量库升级 011：微信支付单关联业务订单。
-- 已有库执行本脚本。旧流水保留原值，业务订单关联字段初始为 NULL。
USE `sst`;

SELECT COUNT(*) INTO @sst_011_tables
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME IN ('biz_order', 'wx_pay_order')
  AND TABLE_TYPE = 'BASE TABLE';

SELECT COUNT(*), COALESCE(SUM(
    DATA_TYPE = 'bigint'
    AND COLUMN_TYPE NOT LIKE '%unsigned%'
    AND COLUMN_TYPE NOT LIKE '%zerofill%'
    AND IS_NULLABLE = 'YES'
    AND COLUMN_DEFAULT IS NULL
    AND EXTRA = ''
), 0) INTO @sst_011_column_count, @sst_011_column_matches
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'wx_pay_order'
  AND COLUMN_NAME = 'biz_order_id';

SELECT COUNT(*), COALESCE(SUM(
    COLUMN_NAME = 'biz_order_id'
    AND SEQ_IN_INDEX = 1
    AND NON_UNIQUE = 1
    AND SUB_PART IS NULL
    AND INDEX_TYPE = 'BTREE'
    AND COLLATION = 'A'
    AND IS_VISIBLE = 'YES'
), 0) INTO @sst_011_index_parts, @sst_011_index_matches
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'wx_pay_order'
  AND INDEX_NAME = 'idx_wx_pay_order_biz_order_id';

SET @sst_011_problem = CASE
    WHEN @sst_011_tables <> 2 THEN '缺少 biz_order 或 wx_pay_order 基础表'
    WHEN @sst_011_column_count > 0 AND @sst_011_column_matches <> 1
        THEN 'wx_pay_order.biz_order_id 定义不一致'
    WHEN @sst_011_index_parts > 0 AND (@sst_011_index_parts <> 1 OR @sst_011_index_matches <> 1)
        THEN 'idx_wx_pay_order_biz_order_id 定义不一致'
    ELSE NULL
END;

SET @sst_011_sql = CASE
    WHEN @sst_011_problem IS NOT NULL OR (@sst_011_column_count = 1 AND @sst_011_index_parts = 1)
        THEN 'DO 0'
    ELSE CONCAT('ALTER TABLE wx_pay_order ', CONCAT_WS(', ',
        IF(@sst_011_column_count = 0,
            'ADD COLUMN biz_order_id BIGINT DEFAULT NULL COMMENT ''业务订单ID，逻辑关联 biz_order.order_id'' AFTER order_id',
            NULL),
        IF(@sst_011_index_parts = 0, 'ADD KEY idx_wx_pay_order_biz_order_id (biz_order_id)', NULL)
    ))
END;

PREPARE sst_011_step FROM @sst_011_sql;
EXECUTE sst_011_step;
DEALLOCATE PREPARE sst_011_step;

SELECT CASE
    WHEN @sst_011_problem IS NOT NULL THEN 'BLOCKED'
    WHEN @sst_011_column_count = 1 AND @sst_011_index_parts = 1 THEN 'ALREADY_APPLIED'
    ELSE 'APPLIED'
END AS migration_status, @sst_011_problem AS detail;
