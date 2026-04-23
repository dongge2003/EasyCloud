package com.easycloud.user.controller;


import com.easycloud.common.context.UserContext;
import com.easycloud.common.result.Result;
import com.easycloud.common.utils.JwtUtil;
import com.easycloud.user.model.dto.ChangeUserDto;
import com.easycloud.user.model.dto.ForgetDto;
import com.easycloud.user.model.dto.UserDto;
import com.easycloud.user.model.entity.UserPo;
import com.easycloud.user.model.vo.CaptchaVo;
import com.easycloud.user.model.dto.LoginDto;
import com.easycloud.user.model.vo.UserVo;
import com.easycloud.user.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/user")
@Slf4j
@Tag(name = "用户接口")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDto loginDto, HttpServletRequest request) {
        log.info("登录 {}", loginDto);

        UserPo user = userService.login(loginDto, request);

        String token = jwtUtil.createToken(user.getId());
        //生成token
        log.info("token: {}", token);

        return Result.success(token);
    }

    @PostMapping("/register")
    public Result<String> Register(@Valid @RequestBody UserDto userDto) {
        log.info("注册: {}", userDto);

        userService.register(userDto);

        return Result.success("注册成功");
    }


    @GetMapping("/info")
    public Result<UserVo> getUserInfo(){
        Long userId = UserContext.getUserId();

        userService.getUserInfo(userId);

        return Result.success(userService.getUserInfo(userId));
    }

    @PostMapping("/change")
    public Result<String> changeUserInfo(@RequestBody ChangeUserDto userDto) {
        log.info("修改用户信息 {}",userDto);

        userService.changeUserInfo(userDto);

        return Result.success("修改成功");
    }


    @GetMapping("/captcha")
    public Result<CaptchaVo> getCaptcha(){
        return userService.getCaptcha();
    }



    @PostMapping("/sendCode")
    public Result<String> sendCode(@RequestParam String email) {
        log.info("发送验证码 {}",email);

        userService.sendCode(email);

        return Result.success("发送成功");
    }

    @PostMapping("/forget")
    public Result<String> forget(@RequestBody ForgetDto forgetDto) {
        log.info("忘记密码 {}",forgetDto);

        userService.forget(forgetDto);

        return Result.success("发送成功");
    }






}
