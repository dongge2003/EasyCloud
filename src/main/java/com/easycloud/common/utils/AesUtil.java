package com.easycloud.common.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

// AES 加密解密工具类（注释中文）
public class AesUtil {

    // 自定义密钥（16/24/32 位），需要你保存在配置文件
    private static final String AES_KEY = "1234567890abcdef";
    private static final String AES_ALGORITHM = "AES";

    // AES 加密，返回字节数组
    public static byte[] encrypt(String data) {
        try {
            // 创建 AES 密钥
            SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(), AES_ALGORITHM);
            // 使用 AES/ECB/PKCS5Padding 模式
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            // 返回加密字节
            return cipher.doFinal(data.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("AES 加密失败", e);
        }
    }

    // AES 解密
    public static String decrypt(byte[] encryptedBytes) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(), AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] result = cipher.doFinal(encryptedBytes);
            return new String(result);
        } catch (Exception e) {
            throw new RuntimeException("AES 解密失败", e);
        }
    }
}
