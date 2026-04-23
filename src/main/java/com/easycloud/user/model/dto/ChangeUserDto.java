package com.easycloud.user.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ChangeUserDto {
    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空") // 确保用户名非空
    private String username;

    /**
     * 邮箱
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确") // 校验邮箱格式
    private String email;

}
