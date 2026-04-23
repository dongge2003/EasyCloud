package com.easycloud.common.config;

import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

@Component
public class MailTemplate {

    // 使用 volatile 进行懒加载，避免频繁 I/O
    private volatile String verificationTemplate;

    /**
     * 获取“验证码邮件模板”，只加载一次，之后缓存
     */
    private String getVerificationTemplate() {
        if (verificationTemplate == null) {
            synchronized (this) {
                if (verificationTemplate == null) {
                    verificationTemplate = loadTemplate("email_template.html");
                }
            }
        }
        return verificationTemplate;
    }

    /**
     * 从 resources/templates 读取 HTML 模板（Java 8 兼容）
     */
    private String loadTemplate(String templateName) {
        try (InputStream inputStream =
                     getClass().getClassLoader().getResourceAsStream("templates/" + templateName)) {

            if (inputStream == null) {
                throw new RuntimeException("模板文件未找到: " + templateName);
            }

            ByteArrayOutputStream result = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;

            // 循环读取内容
            while ((length = inputStream.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }

            return result.toString("UTF-8");

        } catch (Exception e) {
            throw new RuntimeException("读取模板失败: " + templateName, e);
        }
    }

    /**
     * 生成验证码 HTML 内容
     */
    public String buildVerificationHtml(String code) {

        // 获取缓存模板，而不是每次重新读取文件
        String template = getVerificationTemplate();

        // 替换占位符
        return template.replace("{VERIFICATION_CODE}", code);
    }
}
