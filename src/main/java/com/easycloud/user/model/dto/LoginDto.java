package com.easycloud.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginDto {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度必须大于等于 6")
    private String password;


    @NotBlank(message = "验证码不能为空")
    private String code;

    private String captchaId;
}
