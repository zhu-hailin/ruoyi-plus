# 若依

官方若依的升级版基础工程。产品名仍是若依，Java 包名 `com.ruoyi`，Maven 构件名仍是 `ruoyi`。本仓库在官方单体能力上增加了微信小程序登录和阿里云 OSS，供后续业务项目使用。

## 源码

| 部分 | 来源 | 提交 | 版本 |
| --- | --- | --- | --- |
| 后端 `backend/` | [RuoYi-Vue](https://github.com/yangzongzhuan/RuoYi-Vue) `springboot3` 分支 | `68a8b05` | 若依 3.9.2，Spring Boot 3.5.16，Java 17 |
| 前端 `frontend/` | [RuoYi-Vue3](https://github.com/yangzongzhuan/RuoYi-Vue3) | `3c2b70c` | Vue 3、Element Plus、Vite |

官方仓库的默认分支已经是 Spring Boot 4。本仓库跟随后续业务项目使用的 Spring Boot 3 线，并取该分支的最新提交。两份源码的 MIT 许可证分别保留在 `backend/LICENSE` 和 `frontend/LICENSE`，版权声明为 Copyright (c) 2018 RuoYi。

## 构建

需要 Java 17 或更高版本、Maven、Node.js。

```bash
mvn -B -f backend/pom.xml -DskipTests package
npm --prefix frontend install
npm --prefix frontend run build:prod
```

产物为 `backend/ruoyi-admin/target/ruoyi-admin.jar` 和 `frontend/dist/`。

先导入 `backend/sql/ry_20261117.sql` 和 `backend/sql/quartz.sql`。`ry_20261117.sql` 已包含微信小程序用户表。已经导入过旧脚本的库，再执行 `backend/sql/wx_user.sql`。

数据库和 Redis 沿用官方 `backend/ruoyi-admin/src/main/resources/application-druid.yml` 与 `application.yml`。本地上传目录默认 `./uploads`，日志目录默认 `./logs`。

```bash
java -jar backend/ruoyi-admin/target/ruoyi-admin.jar
npm --prefix frontend run dev
```

管理端开发地址是 `http://localhost:5173`，默认账号 `admin` / `admin123`。

## 微信小程序登录

配置在 `backend/ruoyi-admin/src/main/resources/application.yml` 的 `ruoyi.wechat.miniapp`，也可以用环境变量覆盖。仓库里的值只是占位，不能用于真实登录。

| 配置 | 环境变量 | 说明 |
| --- | --- | --- |
| `appid` | `WECHAT_MINIAPP_APPID` | 小程序 AppID |
| `secret` | `WECHAT_MINIAPP_SECRET` | 小程序 AppSecret |
| `jwt-secret` | `WECHAT_MINIAPP_JWT_SECRET` | 小程序令牌密钥，至少 32 个字符，与后台 `token.secret` 分开 |
| `expire-time` | `WECHAT_MINIAPP_EXPIRE_MINUTES` | 有效期，分钟，默认 10080 |

小程序调用 `wx.login` 后，把 `code` 交给后端：

```http
POST /wx/login
Content-Type: application/json

{"code":"微信返回的code"}
```

成功时返回 `token`、`expiresIn`（秒）和 `user`（`userId`、`nickName`、`avatar`）。同一个 openid 再次登录会使用已有用户。首次登录写入 `sys_wx_user`，昵称默认为「微信用户」。

之后请求带 `Authorization: Bearer <token>`：

```http
GET /wx/me
```

这个令牌不能访问后台管理接口。后台登录令牌也不能当作小程序令牌。`status` 为 `1` 的用户无法登录。

## 阿里云 OSS

配置在 `ruoyi.oss`。`enabled` 默认为 `false`，这时 `/common/upload`、`/common/uploads` 和头像上传仍写入本地 `ruoyi.profile`。改为 `true` 后，这些上传写入 OSS，接口返回的地址是 OSS 访问地址。

| 配置 | 环境变量 | 说明 |
| --- | --- | --- |
| `enabled` | `ALIYUN_OSS_ENABLED` | `true` 时启用 |
| `endpoint` | `ALIYUN_OSS_ENDPOINT` | 例如 `https://oss-cn-hangzhou.aliyuncs.com` |
| `region` | `ALIYUN_OSS_REGION` | 例如 `cn-hangzhou` |
| `access-key-id` | `ALIYUN_OSS_ACCESS_KEY_ID` | AccessKey ID |
| `access-key-secret` | `ALIYUN_OSS_ACCESS_KEY_SECRET` | AccessKey Secret |
| `bucket-name` | `ALIYUN_OSS_BUCKET` | Bucket 名称 |
| `domain` | `ALIYUN_OSS_DOMAIN` | 可选，自定义访问域名 |
| `dir` | `ALIYUN_OSS_DIR` | 对象目录前缀，默认 `upload` |

启用后 endpoint、region、密钥和 bucket 都必须填写。缺任何一项时应用启动失败。
