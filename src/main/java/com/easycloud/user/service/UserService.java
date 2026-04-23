package com.easycloud.user.service;


import com.easycloud.common.result.Result;
import com.easycloud.user.model.dto.ChangeUserDto;
import com.easycloud.user.model.dto.ForgetDto;
import com.easycloud.user.model.dto.LoginDto;
import com.easycloud.user.model.dto.UserDto;
import com.easycloud.user.model.entity.UserPo;
import com.easycloud.user.model.vo.CaptchaVo;
import com.easycloud.user.model.vo.UserVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public interface UserService{

    UserPo login(LoginDto loginDto, HttpServletRequest request);

    void register(UserDto userDto);

    UserVo getUserInfo(Long userId);

    void changeUserInfo(ChangeUserDto userDto);

    void sendCode(String email);

    void forget(ForgetDto forgetDto);

    Result<CaptchaVo> getCaptcha();
}
