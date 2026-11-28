package com.ruoyi.common.constant;

/**
 * 缓存的key 常量
 * 
 * @author ruoyi
 */
public class CacheConstants
{
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 小程序 access_token。后缀是 appid。
     */
    public static final String WECHAT_ACCESS_TOKEN_KEY = "wechat:miniapp:access_token:";

    /**
     * 小程序 access_token 刷新锁。后缀是 appid。
     */
    public static final String WECHAT_ACCESS_TOKEN_LOCK_KEY = "wechat:miniapp:access_token:lock:";

    /**
     * 微信支付回调随机串，防止签名时间窗内重放。后缀是公钥序列号和 nonce。
     */
    public static final String WECHAT_PAY_NONCE_KEY = "wx:pay:nonce:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";
}
