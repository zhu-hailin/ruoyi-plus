package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import com.ruoyi.system.domain.SysWxUser;

/**
 * 微信小程序用户
 *
 * @author ruoyi
 */
public interface SysWxUserMapper
{
    @Insert("""
            insert into sys_wx_user (openid, nick_name, status, create_time)
            values (#{openid}, #{nickName}, '0', sysdate())
            on duplicate key update user_id = user_id
            """)
    int insertIfAbsent(@Param("openid") String openid, @Param("nickName") String nickName);

    @Select("""
            select user_id as userId, openid, unionid, nick_name as nickName, avatar, status,
                   login_ip as loginIp, login_date as loginDate
            from sys_wx_user where openid = #{openid}
            """)
    SysWxUser selectByOpenid(String openid);

    @Select("""
            select user_id as userId, openid, unionid, nick_name as nickName, avatar, status,
                   login_ip as loginIp, login_date as loginDate
            from sys_wx_user where user_id = #{userId}
            """)
    SysWxUser selectById(Long userId);

    @Update("""
            update sys_wx_user
            set unionid = ifnull(unionid, #{unionid}),
                login_ip = #{loginIp},
                login_date = sysdate(),
                update_time = sysdate()
            where user_id = #{userId}
            """)
    int updateLogin(SysWxUser user);
}
