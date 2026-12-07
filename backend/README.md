# 若依后端

官方 RuoYi-Vue `springboot3` 分支，版本 3.9.2（Spring Boot 3.5.16，Java 17）。

源码提交：[68a8b05](https://github.com/yangzongzhuan/RuoYi-Vue/commit/68a8b05e4396eb1c331b4d82ae5f4bd482a738d1)

若依上游代码按 [MIT 许可](LICENSE) 使用（Copyright (c) 2018 RuoYi）。本项目原创业务内容见 [项目许可](../LICENSE.md)。

单商户外卖与堂食代码放在 [`biz`](biz) 模块的 `com.ruoyi.biz` 包下，由 `ruoyi-admin` 加载。

若依初始化脚本和随项目引入的微信用户、支付脚本放在 [`sql/ruoyi`](sql/ruoyi)。`ry_20261117.sql` 已包含微信用户和支付建表语句。后续外卖与堂食业务 SQL 放在 [`sql/biz`](sql/biz)。

业务和接口约定见 [项目文档](../docs/单商户外卖文档.md)。
