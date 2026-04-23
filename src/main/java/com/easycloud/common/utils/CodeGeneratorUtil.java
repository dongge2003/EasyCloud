package com.easycloud.common.utils;

import java.util.Random;

/**
 * 验证码生成工具类
 */
public class CodeGeneratorUtil {

    /**
     * 生成指定长度的纯数字验证码
     * @param length 验证码的长度
     * @return 纯数字字符串验证码
     */
    public static String generateNumericCode(int length) {
        // 创建一个 StringBuilder 用于构建验证码字符串
        StringBuilder code = new StringBuilder();
        // 使用 Random 实例来生成随机数
        Random random = new Random();

        // 循环 length 次，每次生成一个 0-9 之间的随机数字
        for (int i = 0; i < length; i++) {
            // 生成 0 到 9 的随机整数
            int digit = random.nextInt(10);
            // 将数字追加到 StringBuilder 中
            code.append(digit);
        }

        return code.toString();
    }

    // ----------------------------------------------------

    // 生成 6 位验证码
    public static String generateCode() {
        return generateNumericCode(6);
    }


}
