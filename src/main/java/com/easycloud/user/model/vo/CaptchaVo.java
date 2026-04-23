package com.easycloud.user.model.vo;

import lombok.Data;

@Data
public class CaptchaVo {
    private String captchaId;
    private String base64Captcha;
}
