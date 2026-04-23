package com.easycloud.user.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easycloud.common.context.UserContext;
import com.easycloud.common.result.BusinessException;
import com.easycloud.common.result.Result;
import com.easycloud.common.result.ReturnCode;
import com.easycloud.common.utils.CodeGeneratorUtil;
import com.easycloud.common.utils.MD5Util;
import com.easycloud.user.mapper.UserMapper;
import com.easycloud.user.model.dto.ChangeUserDto;
import com.easycloud.user.model.dto.ForgetDto;
import com.easycloud.user.model.dto.LoginDto;
import com.easycloud.user.model.dto.UserDto;
import com.easycloud.user.model.entity.UserPo;
import com.easycloud.user.model.vo.CaptchaVo;
import com.easycloud.user.model.vo.UserVo;
import com.easycloud.user.service.EmailService;
import com.easycloud.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.easycloud.common.constant.RedisKeys.*;


@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final EmailService emailService;
    private final StringRedisTemplate redisTemplate;

    @Override
    public UserPo login(LoginDto loginDto, HttpServletRequest request) {
        String userName = loginDto.getUsername();
        UserPo res = userMapper.getByUserName(userName);

        //1.先验证用户是否已存在
        if (res == null) {
            throw new BusinessException(ReturnCode.RC1003);
        }

        //2.验证加密后的密码是否一致
        if (!res.getPassword().equals(loginDto.getPassword())) {
            throw new BusinessException(ReturnCode.RC1004);
        }

        //3.验证验证码是否一致
        String redisCode = redisTemplate.opsForValue().get(CAPTCHA_KEY_PREFIX + loginDto.getCaptchaId());
        if (!redisCode.equals(loginDto.getCode())) {
            throw new BusinessException(ReturnCode.RC1009);
        }

        //更新最后登录时间和ip
        String ip = this.getClientIp(request);
        log.info("用户 {} 登录，登录ip: {}",userName, ip);
        res.setLastLoginTime(LocalDateTime.now());
        res.setLastLoginIp(ip);

        redisTemplate.opsForValue().set("login:" + userName, userName, 5, TimeUnit.MINUTES);
        userMapper.updateById(res);

        return res;
    }

    @Override
    public void register(UserDto userDto) {
        String userName = userDto.getUsername();
        UserPo userCount = userMapper.getByUserName(userName);

        //1.先验证用户是否已存在
        if (userCount != null) {
            throw new BusinessException(ReturnCode.RC1005);
        }

        //添加用户
        UserPo userPo = new UserPo();
        userPo.setUsername(userName);
        //密码加密
        userPo.setPassword(userDto.getPassword());
        userPo.setEmail(userDto.getEmail());
        userPo.setRole((byte) 0);
        userPo.setSpaceTotal(1024 * 1024 * 1024 * 10L);
        userPo.setSpaceUsed(0L);
        userPo.setStatus((byte) 1);
        userPo.setCreateTime(LocalDateTime.now());
        userPo.setUpdateTime(LocalDateTime.now());
        userPo.setLastLoginTime(LocalDateTime.now());
        userMapper.addUser(userPo);
    }

    @Override
    public UserVo getUserInfo(Long userId) {
        UserPo user = userMapper.getById(userId);
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user,userVo);

        return userVo;
    }

    @Override
    public void changeUserInfo(ChangeUserDto userDto) {
        Long userId = UserContext.getUserId();

        UserPo userPo = userMapper.getById(userId);
        userPo.setId(userId);
        userPo.setUsername(userDto.getUsername());
        userPo.setEmail(userDto.getEmail());
        userPo.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(userPo);
    }

    @Override
    public void sendCode(String email) {
        String code = CodeGeneratorUtil.generateCode();
        String key = VERIFICATION_KEY_PREFIX + email;

        redisTemplate.opsForValue().set(key, code, VERIFICATION_EXPIRES_TIME, TimeUnit.MINUTES);

        // 4. 发送邮件
        try {
            // 使用您之前实现的 HTML 邮件发送逻辑
            log.info("向 {} 邮箱发送验证码: {}", email, code);
            emailService.sendCodeMail(email, code);
        } catch (Exception e) {
            // 处理邮件发送失败，可能需要记录日志或回滚数据库操作
            log.error("邮件发送失败: {}", e.getMessage());
            throw new BusinessException(ReturnCode.RC1006);
        }
    }

    @Override
    public void forget(ForgetDto forgetDto) {
        //根据邮箱查询用户
        UserPo user = userMapper.getByEmail(forgetDto.getEmail());
        if (user == null) {
            throw new BusinessException(ReturnCode.RC1003);
        }

        String email = forgetDto.getEmail();
        String key = VERIFICATION_KEY_PREFIX + email;
        String code = redisTemplate.opsForValue().get(key);

        //验证验证码
        if(!forgetDto.getCode().equals(code)){
            throw new BusinessException(ReturnCode.RC1009);
        }

        Long userId = userMapper.selectOne(new QueryWrapper<UserPo>()
                .eq("email",email)).getId();

        // 对新密码进行MD5加密
        userMapper.updatePasswordById(userId, MD5Util.encrypt(forgetDto.getNewPassword()));

    }

    @Override
    public Result<CaptchaVo> getCaptcha() {
        RandomGenerator randomGenerator = new RandomGenerator("0123456789", 4);
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
        lineCaptcha.setGenerator(randomGenerator);
        lineCaptcha.createCode();

        String code = lineCaptcha.getCode();
        String captchaId = UUID.randomUUID().toString();

        String key = CAPTCHA_KEY_PREFIX + captchaId;
        redisTemplate.opsForValue().set(key, code,CAPTCHA_EXPIRES_TIME , TimeUnit.MINUTES);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        lineCaptcha.write(outputStream);
        String base64Captcha = Base64.getEncoder().encodeToString(outputStream.toByteArray());

        CaptchaVo captchaVo = new CaptchaVo();
        captchaVo.setCaptchaId(captchaId);
        captchaVo.setBase64Captcha("data:image/png;base64," + base64Captcha);

        return Result.success(captchaVo);
    }


    /**
     * 获取客户端真实IP地址
     * 兼容代理、负载均衡场景
     */
    private String getClientIp(HttpServletRequest request) {

        // 优先从 X-Forwarded-For 获取（常用于反向代理）
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            // 多级代理时，第一个IP为真实IP
            return ip.split(",")[0];
        }

        // 依次尝试其他常见Header
        ip = request.getHeader("Proxy-Client-IP");
        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        ip = request.getHeader("WL-Proxy-Client-IP");
        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        // 如果都没有，则直接获取
        return request.getRemoteAddr();
    }
}
