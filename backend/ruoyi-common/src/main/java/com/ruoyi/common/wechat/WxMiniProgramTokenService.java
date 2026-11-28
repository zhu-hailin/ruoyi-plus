package com.ruoyi.common.wechat;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;

/**
 * 小程序用户令牌。只包含用户 ID，不能当作后台管理员令牌使用。
 *
 * @author ruoyi
 */
@Component
public class WxMiniProgramTokenService
{
    private static final String ISSUER = "ruoyi";

    private static final String AUDIENCE = "wx-miniapp";

    private static final int MIN_SECRET_LENGTH = 32;

    private final WeChatMiniProgramProperties properties;

    private final SecretKey key;

    private final JwtParser parser;

    public WxMiniProgramTokenService(WeChatMiniProgramProperties properties)
    {
        this.properties = properties;
        String secret = properties.getJwtSecret() == null ? "" : properties.getJwtSecret();
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (!secret.isBlank() && bytes.length >= MIN_SECRET_LENGTH)
        {
            key = new SecretKeySpec(bytes, "HmacSHA256");
            parser = Jwts.parser()
                    .verifyWith(key)
                    .sig().clear().add(Jwts.SIG.HS256).and()
                    .zip().clear().and()
                    .requireIssuer(ISSUER)
                    .requireAudience(AUDIENCE)
                    .build();
        }
        else
        {
            key = null;
            parser = null;
        }
    }

    /**
     * 密钥或有效期未配置时直接失败，避免签出无法校验的令牌。
     */
    public void requireConfigured()
    {
        if (parser == null)
        {
            throw new ServiceException("微信小程序 JWT 密钥未配置或长度不足32个字符，请检查 ruoyi.wechat.miniapp.jwt-secret");
        }
        if (properties.getExpireTime() <= 0)
        {
            throw new ServiceException("微信小程序令牌有效期未配置，请检查 ruoyi.wechat.miniapp.expire-time");
        }
    }

    public String createToken(long userId)
    {
        requireConfigured();
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        long seconds = properties.getExpireTime() * 60L;
        return Jwts.builder()
                .issuer(ISSUER)
                .audience().add(AUDIENCE).and()
                .subject(Long.toString(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(seconds)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public long parseUserId(String token)
    {
        requireConfigured();
        try
        {
            Claims claims = parser.parseSignedClaims(token).getPayload();
            long userId = Long.parseLong(claims.getSubject());
            if (userId <= 0 || claims.getIssuedAt() == null || claims.getExpiration() == null)
            {
                throw new JwtException("用户令牌声明无效");
            }
            return userId;
        }
        catch (JwtException | IllegalArgumentException e)
        {
            throw new ServiceException("用户令牌无效或已过期，请重新登录");
        }
    }

    public long getExpiresInSeconds()
    {
        return properties.getExpireTime() * 60L;
    }
}
