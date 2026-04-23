package com.easycloud.common.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * 预览 Token 工具类
 *
 * 中文说明：
 * 1. 用于生成带过期时间的预览 token（类似 MinIO presigned URL）
 * 2. 无状态设计，不依赖 Redis / DB
 * 3. 支持防篡改校验（HMAC）
 */
public class PreviewTokenUtil {

    // 中文注释：签名密钥（务必放到配置文件中，不要硬编码）
    private static final String SECRET_KEY = "preview-secret-key";

    // 中文注释：分隔符
    private static final String SEPARATOR = "|";

    /**
     * 生成预览 token
     *
     * @param storagePath 文件真实存储路径
     * @param expireDuration 过期时长
     * @param unit 时间单位
     * @return token 字符串
     */
    public static String generateToken(
            String storagePath,
            long expireDuration,
            TimeUnit unit
    ) {
        long expireAt = System.currentTimeMillis() + unit.toMillis(expireDuration);

        // 中文注释：token 原始内容
        String data = storagePath + SEPARATOR + expireAt;

        // 中文注释：生成签名
        String sign = hmacSha256(data, SECRET_KEY);

        // 中文注释：最终 token 内容
        String tokenRaw = data + SEPARATOR + sign;

        // 中文注释：URL 安全 Base64 编码
        return Base64.getUrlEncoder()
                .encodeToString(tokenRaw.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 解析并校验 token，返回 storagePath
     *
     * @param token 前端传入的 token
     * @return storagePath
     */
    public static String parseAndValidate(String token) {
        try {
            String raw = new String(
                    Base64.getUrlDecoder().decode(token),
                    StandardCharsets.UTF_8
            );

            String[] parts = raw.split("\\|");
            if (parts.length != 3) {
                throw new RuntimeException("非法预览 token");
            }

            String storagePath = parts[0];
            long expireAt = Long.parseLong(parts[1]);
            String sign = parts[2];

            // 中文注释：校验是否过期
            if (System.currentTimeMillis() > expireAt) {
                throw new RuntimeException("预览链接已过期");
            }

            // 中文注释：重新计算签名，防止 token 被篡改
            String expectedSign = hmacSha256(
                    storagePath + SEPARATOR + expireAt,
                    SECRET_KEY
            );

            if (!expectedSign.equals(sign)) {
                throw new RuntimeException("预览 token 校验失败");
            }

            return storagePath;
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("预览 token 解析失败", e);
        }
    }

    /**
     * HmacSHA256 签名
     */
    private static String hmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey =
                    new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);

            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("HMAC 签名失败", e);
        }
    }

    private PreviewTokenUtil() {
        // 中文注释：工具类禁止实例化
    }
}
