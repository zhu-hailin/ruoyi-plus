-- 存量库升级 007：补充基础物理外键、分类索引和后台备注字段
-- 仅用于已执行 001 至 006 的 sst 库。新库直接执行更新后的建表脚本。
-- 执行期间暂停业务写入。预检返回 BLOCKED 时，本次跳过所有表结构修改。
USE `sst`;

SET SESSION FOREIGN_KEY_CHECKS = 1;

-- 将预期定义和 ALTER 子句放在一起，便于核对并支持重复执行。
SET @sst_007_manifest = JSON_ARRAY(
    JSON_OBJECT('kind', 'COLUMN', 'table', 'biz_merchant', 'name', 'remark',
        'signature', 'varchar:500:YES:NULL:PLAIN',
        'ddl', 'ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT ''后台内部备注'''),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_merchant_admin', 'name', 'fk_biz_merchant_admin_merchant',
        'signature', 'merchant_id->sst.biz_merchant(merchant_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_merchant_admin_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'INDEX', 'table', 'biz_dish_category', 'name', 'uk_biz_dish_category_merchant_category',
        'signature', 'unique:merchant_id,category_id:whole',
        'ddl', 'ADD UNIQUE KEY uk_biz_dish_category_merchant_category (merchant_id, category_id)'),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_dish_category', 'name', 'fk_biz_dish_category_merchant',
        'signature', 'merchant_id->sst.biz_merchant(merchant_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_dish_category_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'COLUMN', 'table', 'biz_dish', 'name', 'remark',
        'signature', 'varchar:500:YES:NULL:PLAIN',
        'ddl', 'ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT ''后台内部备注'''),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_dish', 'name', 'fk_biz_dish_merchant',
        'signature', 'merchant_id->sst.biz_merchant(merchant_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_dish_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_dish', 'name', 'fk_biz_dish_merchant_category',
        'signature', 'merchant_id,category_id->sst.biz_dish_category(merchant_id,category_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_dish_merchant_category FOREIGN KEY (merchant_id, category_id) REFERENCES biz_dish_category (merchant_id, category_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_dish_spec', 'name', 'fk_biz_dish_spec_dish',
        'signature', 'dish_id->sst.biz_dish(dish_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_dish_spec_dish FOREIGN KEY (dish_id) REFERENCES biz_dish (dish_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'COLUMN', 'table', 'biz_combo', 'name', 'remark',
        'signature', 'varchar:500:YES:NULL:PLAIN',
        'ddl', 'ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT ''后台内部备注'''),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_combo', 'name', 'fk_biz_combo_merchant',
        'signature', 'merchant_id->sst.biz_merchant(merchant_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_combo_merchant FOREIGN KEY (merchant_id) REFERENCES biz_merchant (merchant_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_combo_group', 'name', 'fk_biz_combo_group_combo',
        'signature', 'combo_id->sst.biz_combo(combo_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_combo_group_combo FOREIGN KEY (combo_id) REFERENCES biz_combo (combo_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_combo_group_item', 'name', 'fk_biz_combo_group_item_group',
        'signature', 'group_id->sst.biz_combo_group(group_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_combo_group_item_group FOREIGN KEY (group_id) REFERENCES biz_combo_group (group_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_combo_group_item', 'name', 'fk_biz_combo_group_item_dish',
        'signature', 'dish_id->sst.biz_dish(dish_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_combo_group_item_dish FOREIGN KEY (dish_id) REFERENCES biz_dish (dish_id) ON DELETE RESTRICT ON UPDATE RESTRICT'),
    JSON_OBJECT('kind', 'COLUMN', 'table', 'biz_order', 'name', 'remark',
        'signature', 'varchar:500:YES:NULL:PLAIN',
        'ddl', 'ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT ''后台内部备注'''),
    JSON_OBJECT('kind', 'FK', 'table', 'biz_order_item', 'name', 'fk_biz_order_item_order',
        'signature', 'order_id->sst.biz_order(order_id)/RESTRICT/RESTRICT',
        'ddl', 'ADD CONSTRAINT fk_biz_order_item_order FOREIGN KEY (order_id) REFERENCES biz_order (order_id) ON DELETE RESTRICT ON UPDATE RESTRICT')
);

-- 先核对表是否存在并为 InnoDB，避免缺表时执行孤儿查询。
SELECT COALESCE(JSON_ARRAYAGG(JSON_OBJECT(
    'table', expected.table_name, 'problem', IF(t.TABLE_NAME IS NULL, '缺少表', '表引擎不是 InnoDB'))), JSON_ARRAY())
INTO @sst_007_bad_tables
FROM (
    SELECT DISTINCT table_name
    FROM JSON_TABLE(@sst_007_manifest, '$[*]' COLUMNS (table_name VARCHAR(64) PATH '$.table')) AS m
) AS expected
LEFT JOIN information_schema.TABLES AS t
    ON t.TABLE_SCHEMA = DATABASE() AND BINARY t.TABLE_NAME = BINARY expected.table_name
WHERE t.TABLE_NAME IS NULL OR t.ENGINE IS NULL OR t.ENGINE <> 'InnoDB';

-- 比对实际字段、索引和外键。已存在的等价定义跳过，同名冲突整批拦截。
WITH expected AS (
    SELECT m.*
    FROM JSON_TABLE(@sst_007_manifest, '$[*]' COLUMNS (
        step_no FOR ORDINALITY,
        kind VARCHAR(8) PATH '$.kind',
        table_name VARCHAR(64) PATH '$.table',
        object_name VARCHAR(64) PATH '$.name',
        signature VARCHAR(255) PATH '$.signature',
        ddl VARCHAR(512) PATH '$.ddl'
    )) AS m
), actual AS (
    SELECT 'COLUMN' AS kind, TABLE_NAME AS table_name, COLUMN_NAME AS object_name,
           CONCAT(DATA_TYPE, ':', COALESCE(CHARACTER_MAXIMUM_LENGTH, 0), ':', IS_NULLABLE, ':',
                  IF(COLUMN_DEFAULT IS NULL, 'NULL', 'VALUE'), ':',
                  IF(EXTRA = '', 'PLAIN', 'OTHER')) AS signature
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND COLUMN_NAME = 'remark'

    UNION ALL

    SELECT 'INDEX', TABLE_NAME, INDEX_NAME,
           CONCAT(IF(MAX(NON_UNIQUE) = 0, 'unique:', 'index:'),
                  GROUP_CONCAT(COALESCE(COLUMN_NAME, '?') ORDER BY SEQ_IN_INDEX),
                  IF(SUM(SUB_PART IS NOT NULL) = 0, ':whole', ':prefix'))
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_dish_category'
    GROUP BY TABLE_NAME, INDEX_NAME

    UNION ALL

    SELECT 'FK', k.TABLE_NAME, k.CONSTRAINT_NAME,
           CONCAT(GROUP_CONCAT(k.COLUMN_NAME ORDER BY k.ORDINAL_POSITION),
                  '->', k.REFERENCED_TABLE_SCHEMA, '.', k.REFERENCED_TABLE_NAME, '(',
                  GROUP_CONCAT(k.REFERENCED_COLUMN_NAME ORDER BY k.ORDINAL_POSITION), ')/',
                  IF(r.DELETE_RULE = 'NO ACTION', 'RESTRICT', r.DELETE_RULE), '/',
                  IF(r.UPDATE_RULE = 'NO ACTION', 'RESTRICT', r.UPDATE_RULE))
    FROM information_schema.KEY_COLUMN_USAGE AS k
    JOIN information_schema.REFERENTIAL_CONSTRAINTS AS r
        ON r.CONSTRAINT_SCHEMA = k.CONSTRAINT_SCHEMA
        AND r.TABLE_NAME = k.TABLE_NAME AND r.CONSTRAINT_NAME = k.CONSTRAINT_NAME
    WHERE k.CONSTRAINT_SCHEMA = DATABASE() AND k.REFERENCED_TABLE_NAME IS NOT NULL
    GROUP BY k.TABLE_NAME, k.CONSTRAINT_NAME, k.REFERENCED_TABLE_SCHEMA, k.REFERENCED_TABLE_NAME,
             r.DELETE_RULE, r.UPDATE_RULE
), compared AS (
    SELECT e.*,
           CASE
               WHEN EXISTS (
                   SELECT 1 FROM actual AS a
                   WHERE BINARY a.kind = BINARY e.kind AND BINARY a.object_name = BINARY e.object_name
                     AND (BINARY a.table_name = BINARY e.table_name OR e.kind = 'FK')
                     AND (BINARY a.table_name <> BINARY e.table_name OR BINARY a.signature <> BINARY e.signature)
               ) THEN 'CONFLICT'
               WHEN EXISTS (
                   SELECT 1 FROM actual AS a
                   WHERE BINARY a.kind = BINARY e.kind AND BINARY a.table_name = BINARY e.table_name
                     AND BINARY a.signature = BINARY e.signature
                     AND (e.kind <> 'COLUMN' OR BINARY a.object_name = BINARY e.object_name)
               ) THEN 'EXISTS'
               ELSE 'ADD'
           END AS change_state
    FROM expected AS e
)
SELECT JSON_ARRAYAGG(JSON_OBJECT('step', step_no, 'table', table_name, 'name', object_name,
                                'state', change_state, 'ddl', ddl))
INTO @sst_007_changes
FROM compared;

-- 孤儿和跨商户分类只输出数量和一个示例主键。分类示例为菜品 ID/商户 ID/分类 ID。
SET @sst_007_statement = IF(JSON_LENGTH(@sst_007_bad_tables) = 0,
'SELECT COALESCE(JSON_ARRAYAGG(JSON_OBJECT(
    ''name'', issue_name, ''count'', bad_count, ''example'', example_id)), JSON_ARRAY())
INTO @sst_007_orphans
FROM (
    SELECT ''fk_biz_merchant_admin_merchant'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.merchant_id AS CHAR)) AS example_id
    FROM biz_merchant_admin AS c
    LEFT JOIN biz_merchant AS p ON p.merchant_id = c.merchant_id
    WHERE p.merchant_id IS NULL
    UNION ALL
    SELECT ''fk_biz_dish_category_merchant'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.category_id AS CHAR)) AS example_id
    FROM biz_dish_category AS c
    LEFT JOIN biz_merchant AS p ON p.merchant_id = c.merchant_id
    WHERE p.merchant_id IS NULL
    UNION ALL
    SELECT ''fk_biz_dish_merchant'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.dish_id AS CHAR)) AS example_id
    FROM biz_dish AS c
    LEFT JOIN biz_merchant AS p ON p.merchant_id = c.merchant_id
    WHERE p.merchant_id IS NULL
    UNION ALL
    SELECT ''fk_biz_dish_merchant_category'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(CONCAT(c.dish_id, ''/'', c.merchant_id, ''/'', c.category_id) AS CHAR)) AS example_id
    FROM biz_dish AS c
    LEFT JOIN biz_dish_category AS p ON p.merchant_id = c.merchant_id AND p.category_id = c.category_id
    WHERE c.category_id IS NOT NULL AND p.category_id IS NULL
    UNION ALL
    SELECT ''fk_biz_dish_spec_dish'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.spec_id AS CHAR)) AS example_id
    FROM biz_dish_spec AS c
    LEFT JOIN biz_dish AS p ON p.dish_id = c.dish_id
    WHERE p.dish_id IS NULL
    UNION ALL
    SELECT ''fk_biz_combo_merchant'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.combo_id AS CHAR)) AS example_id
    FROM biz_combo AS c
    LEFT JOIN biz_merchant AS p ON p.merchant_id = c.merchant_id
    WHERE p.merchant_id IS NULL
    UNION ALL
    SELECT ''fk_biz_combo_group_combo'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.group_id AS CHAR)) AS example_id
    FROM biz_combo_group AS c
    LEFT JOIN biz_combo AS p ON p.combo_id = c.combo_id
    WHERE p.combo_id IS NULL
    UNION ALL
    SELECT ''fk_biz_combo_group_item_group'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(CONCAT(c.group_id, ''/'', c.dish_id) AS CHAR)) AS example_id
    FROM biz_combo_group_item AS c
    LEFT JOIN biz_combo_group AS p ON p.group_id = c.group_id
    WHERE p.group_id IS NULL
    UNION ALL
    SELECT ''fk_biz_combo_group_item_dish'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(CONCAT(c.group_id, ''/'', c.dish_id) AS CHAR)) AS example_id
    FROM biz_combo_group_item AS c
    LEFT JOIN biz_dish AS p ON p.dish_id = c.dish_id
    WHERE p.dish_id IS NULL
    UNION ALL
    SELECT ''fk_biz_order_item_order'' AS issue_name, COUNT(*) AS bad_count,
           MIN(CAST(c.order_item_id AS CHAR)) AS example_id
    FROM biz_order_item AS c
    LEFT JOIN biz_order AS p ON p.order_id = c.order_id
    WHERE p.order_id IS NULL
) AS issues
WHERE bad_count > 0',
'SET @sst_007_orphans = JSON_ARRAY()');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SELECT COUNT(*) INTO @sst_007_conflicts
FROM JSON_TABLE(@sst_007_changes, '$[*]' COLUMNS (change_state VARCHAR(12) PATH '$.state')) AS c
WHERE change_state = 'CONFLICT';

SET @sst_007_blocked = JSON_LENGTH(@sst_007_bad_tables) > 0
    OR JSON_LENGTH(@sst_007_orphans) > 0 OR @sst_007_conflicts > 0;

SELECT IF(@sst_007_blocked, 'BLOCKED', 'READY') AS preflight_status;
SELECT table_name, problem FROM JSON_TABLE(@sst_007_bad_tables, '$[*]' COLUMNS (
    table_name VARCHAR(64) PATH '$.table', problem VARCHAR(64) PATH '$.problem'
)) AS issues;
SELECT table_name, object_name FROM JSON_TABLE(@sst_007_changes, '$[*]' COLUMNS (
    table_name VARCHAR(64) PATH '$.table', object_name VARCHAR(64) PATH '$.name',
    change_state VARCHAR(12) PATH '$.state'
)) AS changes WHERE change_state = 'CONFLICT';
SELECT foreign_key_name, bad_count, example_id FROM JSON_TABLE(@sst_007_orphans, '$[*]' COLUMNS (
    foreign_key_name VARCHAR(64) PATH '$.name', bad_count BIGINT PATH '$.count', example_id VARCHAR(128) PATH '$.example'
)) AS issues;

-- 预检通过后，每张表将缺少的项目合并到一次 ALTER TABLE。
WITH pending AS (
    SELECT * FROM JSON_TABLE(@sst_007_changes, '$[*]' COLUMNS (
        step_no INT PATH '$.step', table_name VARCHAR(64) PATH '$.table',
        change_state VARCHAR(12) PATH '$.state', ddl VARCHAR(512) PATH '$.ddl'
    )) AS c
    WHERE @sst_007_blocked = 0 AND change_state = 'ADD'
), table_alters AS (
    SELECT table_name, CONCAT('ALTER TABLE ', table_name, ' ',
           GROUP_CONCAT(ddl ORDER BY step_no SEPARATOR ', ')) AS statement_text
    FROM pending GROUP BY table_name
)
SELECT COALESCE(JSON_OBJECTAGG(table_name, statement_text), JSON_OBJECT())
INTO @sst_007_pending FROM table_alters;

-- 保持依赖顺序，先建立分类表的唯一索引，再添加菜品组合外键。
SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_merchant')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_merchant_admin')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_dish_category')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_dish')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_dish_spec')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_combo')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_combo_group')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_combo_group_item')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_order')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SET @sst_007_statement = COALESCE(JSON_UNQUOTE(JSON_EXTRACT(@sst_007_pending, '$.biz_order_item')), 'DO 0');
PREPARE sst_007_step FROM @sst_007_statement;
EXECUTE sst_007_step;
DEALLOCATE PREPARE sst_007_step;

SELECT CASE
    WHEN @sst_007_blocked THEN 'BLOCKED'
    WHEN JSON_LENGTH(@sst_007_pending) = 0 THEN 'ALREADY_APPLIED'
    ELSE 'APPLIED'
END AS upgrade_status;
