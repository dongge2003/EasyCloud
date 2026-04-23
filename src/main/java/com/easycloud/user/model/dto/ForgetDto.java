package com.easycloud.user.model.dto;

import lombok.Data;

@Data
public class ForgetDto {
    private String email;
    private String code;
    private String newPassword;
}
