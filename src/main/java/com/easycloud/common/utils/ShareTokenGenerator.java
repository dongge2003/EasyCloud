package com.easycloud.common.utils;

import java.math.BigInteger;
import java.security.SecureRandom;

public class ShareTokenGenerator {

    // Base62字符集
    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    // 使用高强度安全随机数
    private static final SecureRandom secureRandom = new SecureRandom();


    private static final int DEFAULT_BYTE_LENGTH = 12;

    /**
     * 生成分享Token
     *
     * @return Base62编码后的token
     */
    public static String generateToken() {
        // 生成安全随机字节
        byte[] bytes = new byte[DEFAULT_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);

        // 转换为正整数
        BigInteger bigInt = new BigInteger(1, bytes);

        // Base62编码
        return base62Encode(bigInt);
    }

    /**
     * Base62编码
     */
    private static String base62Encode(BigInteger value) {
        StringBuilder sb = new StringBuilder();
        BigInteger base = BigInteger.valueOf(62);

        while (value.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divRem = value.divideAndRemainder(base);
            sb.append(BASE62.charAt(divRem[1].intValue()));
            value = divRem[0];
        }

        return sb.reverse().toString();
    }
}
