# 若依

官方若依的升级版基础工程。产品名仍是若依，Java 包名 `com.ruoyi`，Maven 构件名仍是 `ruoyi`。本仓库在官方单体能力上增加了微信小程序登录、微信支付、微信服务端接口、阿里云短信、阿里云 OSS 和腾讯云 COS，供后续业务项目注入使用。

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

先导入 `backend/sql/ry_20261117.sql` 和 `backend/sql/quartz.sql`。`ry_20261117.sql` 已包含微信小程序用户表和微信支付表。已经导入过旧脚本的库，再执行 `backend/sql/wx_user.sql` 和 `backend/sql/wx_pay.sql`。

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

启用后 endpoint、region、密钥和 bucket 都必须填写。缺任何一项，或者仍是 `your-` 开头的占位符时，应用启动失败。

文件实际写入哪里由 `ruoyi.storage.type` 决定，见下一节。`type` 保持默认 `local` 且 `oss.enabled=true` 时，仍然写入阿里云，和原来的开关一致。

## 文件存储

`/common/upload`、`/common/uploads` 和头像上传只写入一个地方。

| `ruoyi.storage.type` | `ruoyi.oss.enabled` | 实际存储 |
| --- | --- | --- |
| `local`（默认） | `false`（默认） | 本地 `ruoyi.profile` |
| `local` | `true` | 阿里云 OSS |
| `aliyun` | `false` 或 `true` | 阿里云 OSS |
| `tencent` | `false` | 腾讯云 COS |

`type=tencent` 且 `oss.enabled=true` 时启动失败，避免同一次上传写到两朵云。`type` 可用环境变量 `RUOYI_STORAGE_TYPE` 覆盖。

业务代码注入 `FileStorageService` 即可，不需要关心当前是哪一家。

## 腾讯云 COS

配置在 `ruoyi.cos`。只有 `ruoyi.storage.type=tencent` 时才会创建客户端并上传。

| 配置 | 环境变量 | 说明 |
| --- | --- | --- |
| `secret-id` | `TENCENT_COS_SECRET_ID` | SecretId |
| `secret-key` | `TENCENT_COS_SECRET_KEY` | SecretKey |
| `region` | `TENCENT_COS_REGION` | 例如 `ap-guangzhou` |
| `bucket-name` | `TENCENT_COS_BUCKET` | 存储桶，通常带 APPID 后缀 |
| `domain` | `TENCENT_COS_DOMAIN` | 可选，自定义访问域名 |
| `dir` | `TENCENT_COS_DIR` | 对象目录前缀，默认 `upload` |

未填 `domain` 时，访问地址是 `https://{bucket}.cos.{region}.myqcloud.com/{对象名}`。选中腾讯云后，密钥、region 和 bucket 缺一不可，占位符也会让启动失败。需要直接操作对象时注入 `CosTemplate`。

## 微信服务端接口

配置在 `ruoyi.wechat.server`。access_token、订阅消息和手机号快速验证都复用 `ruoyi.wechat.miniapp` 的 AppID 和 AppSecret，没有第二套小程序密钥。`enabled` 默认为 `false`。打开后 AppID 或 AppSecret 仍是占位符时，应用启动失败。

| 配置 | 环境变量 | 说明 |
| --- | --- | --- |
| `enabled` | `WECHAT_SERVER_ENABLED` | `true` 时启用 |
| `token-refresh-margin-seconds` | `WECHAT_TOKEN_REFRESH_MARGIN_SECONDS` | 比微信返回的 `expires_in` 提前这么多秒刷新，默认 300 |
| `miniprogram-state` | `WECHAT_SUBSCRIBE_STATE` | 订阅消息跳转版本：`formal`、`developer`、`trial`，默认 `formal` |
| `lang` | `WECHAT_SUBSCRIBE_LANG` | `zh_CN`、`en_US`、`zh_HK`、`zh_TW`，默认 `zh_CN` |
| `templates.<键>` | 自行命名 | 订阅消息模板 ID，例如 `order-status: ${WECHAT_SUBSCRIBE_TEMPLATE_ORDER_STATUS:your-template-id}` |

access_token 走[稳定版接口](https://developers.weixin.qq.com/miniprogram/dev/server/API/mp-access-token/api_getstableaccesstoken.html)，`force_refresh` 固定为 `false`。Redis 键是 `wechat:miniapp:access_token:{appid}`，过期时间是 `expires_in` 减去提前量，并且一定短于 `expires_in`。注入 `WeChatAccessTokenService` 调用 `getAccessToken()`。

订阅消息和短信由业务代码注入 Bean 调用，不提供匿名 HTTP 接口。模板 ID 放在上面的 `templates` 里：

```java
subscribeMessageService.sendByTemplateKey(openid, "order-status", "pages/order/detail?id=1", data);
```

`data` 的键是模板字段名，值是展示内容，例如 `phrase3=审核通过`。也可以调用 `send(openid, templateId, page, data)`，但 `templateId` 仍应来自配置，占位符会被拒绝。

手机号快速验证需要小程序令牌。服务端把当前用户的 openid 一并交给微信，核对 code 是否属于该用户。

```http
POST /wx/phone
Authorization: Bearer <小程序token>
Content-Type: application/json

{"code":"getPhoneNumber 按钮返回的 code"}
```

成功时 `data` 包含 `phoneNumber`、`purePhoneNumber` 和 `countryCode`。这个接口不把手机号写入数据库。

## 微信支付

配置在 `ruoyi.wechat.pay`，使用微信支付 APIv3 和[微信支付公钥](https://pay.weixin.qq.com/doc/v3/merchant/4013053249)验签。小程序下单用的 AppID 就是 `ruoyi.wechat.miniapp.appid`。`enabled` 默认为 `false`。打开后商户号、证书序列号、私钥、公钥、APIv3 密钥、两个回调地址和小程序 AppID 都必须换成真实值，否则启动失败。

| 配置 | 环境变量 | 说明 |
| --- | --- | --- |
| `enabled` | `WECHAT_PAY_ENABLED` | `true` 时启用 |
| `mch-id` | `WECHAT_PAY_MCH_ID` | 商户号 |
| `merchant-serial-number` | `WECHAT_PAY_MERCHANT_SERIAL` | 商户 API 证书序列号 |
| `private-key` | `WECHAT_PAY_PRIVATE_KEY` | 商户 API 私钥 PEM。环境变量里用 `\n` 表示换行 |
| `public-key-id` | `WECHAT_PAY_PUBLIC_KEY_ID` | 微信支付公钥 ID，形如 `PUB_KEY_ID_` 开头 |
| `public-key` | `WECHAT_PAY_PUBLIC_KEY` | 微信支付公钥 PEM |
| `api-v3-key` | `WECHAT_PAY_API_V3_KEY` | APIv3 密钥，32 字节 |
| `notify-url` | `WECHAT_PAY_NOTIFY_URL` | 支付结果回调，https，不能带查询参数 |
| `refund-notify-url` | `WECHAT_PAY_REFUND_NOTIFY_URL` | 退款结果回调，https，不能带查询参数 |
| `expire-minutes` | `WECHAT_PAY_EXPIRE_MINUTES` | 订单可支付分钟数，默认 120 |

回调会拒绝偏离当前时间 5 分钟以上的报文，再用微信支付公钥验签并解密。`WECHATPAY/SIGNTEST/` 探测流量走同一套验签，失败时返回 HTTP 401 和 `{"code":"FAIL","message":"回调签名无效"}`。验签通过后，随机串写入 Redis（键 `wx:pay:nonce:{公钥ID}:{nonce}`，保留 10 分钟）。通知编号写入 `wx_pay_notify`，重复通知直接返回成功。支付金额、商户号、AppID 和 openid 与本地订单不一致时不改订单状态，并返回 HTTP 500，让微信重试。处理成功返回 HTTP 204，没有包体。

小程序下单、关单和查单使用小程序令牌。openid 取自当前登录用户，不接受前端传入。

```http
POST /wx/pay/jsapi
Authorization: Bearer <小程序token>
Content-Type: application/json

{"description":"示例商品","amountTotal":1,"outTradeNo":"可选，6到32位","attach":"可选"}
```

`amountTotal` 单位是分。成功时 `data` 可直接交给 `wx.requestPayment`：`timeStamp`、`nonceStr`、`package`、`signType`、`paySign`，另外带回 `appId` 和 `outTradeNo`。

```http
POST /wx/pay/close
Authorization: Bearer <小程序token>
Content-Type: application/json

{"outTradeNo":"商户订单号"}
```

```http
GET /wx/pay/order?outTradeNo=商户订单号
Authorization: Bearer <小程序token>
```

返回 `outTradeNo`、`description`、`amountTotal`、`refundedAmount`、`tradeState` 和 `successTime`。

退款使用后台登录令牌。管理员账号可以调用；其他账号需要权限 `wx:pay:refund`。退款金额不能超过订单剩余可退金额，原订单金额以本地记录为准。

```http
POST /system/wx/pay/refund
Authorization: Bearer <后台token>
Content-Type: application/json

{"outTradeNo":"商户订单号","outRefundNo":"可选","refundAmount":1,"reason":"可选"}
```

```http
GET /system/wx/pay/refund?outRefundNo=商户退款单号
Authorization: Bearer <后台token>
```

支付和退款回调地址分别是 `POST /wx/pay/notify` 和 `POST /wx/pay/refund/notify`，由微信服务器调用，不使用登录令牌。

后续业务注入 `WeChatPayTemplate` 可调用下单、查单、关单、退款和退款查询。回调验签注入 `WeChatPayNotifyVerifier`。订单状态由 `IWxPayOrderService` 写入 `wx_pay_order` 和 `wx_pay_refund`，这两张表只使用逻辑关联，没有物理外键。

## 阿里云短信

配置在 `ruoyi.sms.aliyun`。`enabled` 默认为 `false`。打开后 AccessKey、endpoint 和签名都必须填写，占位符会导致启动失败。签名固定使用这里的 `sign-name`。

| 配置 | 环境变量 | 说明 |
| --- | --- | --- |
| `enabled` | `ALIYUN_SMS_ENABLED` | `true` 时启用 |
| `access-key-id` | `ALIYUN_SMS_ACCESS_KEY_ID` | AccessKey ID |
| `access-key-secret` | `ALIYUN_SMS_ACCESS_KEY_SECRET` | AccessKey Secret |
| `endpoint` | `ALIYUN_SMS_ENDPOINT` | 短信服务地址。公共地址填写 `dysmsapi.aliyuncs.com` |
| `sign-name` | `ALIYUN_SMS_SIGN_NAME` | 已审核的短信签名 |
| `templates.<键>` | 自行命名 | 模板 CODE，例如 `verify-code: ${ALIYUN_SMS_TEMPLATE_VERIFY:your-template-code}` |

注入 `AliyunSmsTemplate`：

```java
smsTemplate.sendByTemplateKey("13800000000", "verify-code", Map.of("code", "123456"));
```

模板变量名和模板 CODE 都来自短信控制台，写在配置里。`send` 返回阿里云 `BizId`。
