package com.easycloud.user.service;

import com.easycloud.common.config.MailTemplate;
import jakarta.annotation.Resource;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;


@Service
public class EmailService {
    @Resource
    private MailTemplate mailTemplate;

    @Resource
    private JavaMailSender javaMailSender;


    public void sendCodeMail(String to, String code) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            message.setFrom("dongjiancheng2003@163.com");
            helper.setTo(to);
            helper.setSubject("EasyCloud 验证码");

            // 构建 HTML 内容
            String htmlContent = mailTemplate.buildVerificationHtml(code);

            helper.setText(htmlContent, true);

            javaMailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("发送 HTML 邮件失败", e);
        }
    }
}
