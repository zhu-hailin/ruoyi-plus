package com.ruoyi.common.wechat;

import com.ruoyi.common.exception.ServiceException;

/**
 * 保存当前小程序请求的用户资料。
 */
public final class WxUserContext {
    private static final ThreadLocal<CurrentUser> CURRENT_USER = new ThreadLocal<>();

    private WxUserContext() {
    }

    /**
     * 读取本次请求已通过鉴权的用户资料。
     *
     * @return 当前用户资料
     * @throws ServiceException 当前请求没有登录用户
     */
    public static CurrentUser getCurrentUser() {
        CurrentUser user = CURRENT_USER.get();
        if (user == null) {
            throw new ServiceException("请先登录", 401);
        }
        return user;
    }

    /**
     * 绑定当前线程已通过鉴权的用户。
     *
     * @param user 已验证的用户资料
     */
    public static void setCurrentUser(CurrentUser user) {
        CURRENT_USER.set(user);
    }

    /**
     * 请求结束或交还工作线程时清理用户资料。
     */
    public static void clear() {
        CURRENT_USER.remove();
    }

    /**
     * 当前用户的只读资料。
     *
     * @param userId 微信用户 ID
     * @param nickName 微信用户昵称
     * @param avatar 微信用户头像
     */
    public record CurrentUser(long userId, String nickName, String avatar) {
    }
}
