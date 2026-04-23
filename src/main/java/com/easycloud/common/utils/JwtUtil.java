package com.easycloud.common.utils;

import com.easycloud.common.result.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import static com.easycloud.common.result.ReturnCode.RC10010;

@Component
@Slf4j
public class JwtUtil {

    // 秘钥
    @Value("${jwt.secret}")
    private String SECRET;

    // 过期时间
    @Value("${jwt.expire}")
    private Long EXPIRE;

    // 真正用于签名的 Key 对象
    private Key key;

    /**
     * 初始化签名 Key
     * 0.11.x 必须使用 Key 对象，不能再直接用字符串
     */
    @PostConstruct
    public void init() {
        // HS256 要求密钥长度 >= 32 字节
        key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 Token
     */
    public String createToken(Long userId) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(key) // 新版本写法
                .compact();
    }

    /**
     * 解析 Token
     */
    public Long parseToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return Long.valueOf(claims.getSubject());
        } catch (Exception e) {
            log.error("解析token失败 {}",e);
            throw new BusinessException(RC10010);
        }
    }

    /**
     * 验证 Token
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 刷新 Token
     */
    public String refreshToken(String token) {
        try {
            Long userId = parseToken(token);
            return createToken(userId);
        } catch (Exception e) {
            throw new RuntimeException("无法刷新令牌！", e);
        }
    }
}