package com.easycloud.common.aspect;

import com.easycloud.common.annotation.ApiLimit;
import com.easycloud.common.utils.RequestUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 接口限流切面, 通过注解 {@link ApiLimit} 进行限流.
 *
 * @author zhaojun
 */
@Aspect
@Component
@Slf4j
public class ApiLimitAspect {



    /**
     * 在标记了 {@link ApiLimit} 注解的方法执行前进行限流校验.
     *
     * @param joinPoint 切点
     */
    @Before("@annotation(apiLimit)")
    public void before(JoinPoint joinPoint, ApiLimit apiLimit) {
        // 获取当前请求的方法上的注解中设置的值
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 反射获取当前被调用的方法
        Method method = signature.getMethod();

        int timeout = apiLimit.timeout();
        TimeUnit timeUnit = apiLimit.timeUnit();
        long millis = timeUnit.toMillis(timeout);
        long maxCount = apiLimit.maxCount();

        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder
                        .getRequestAttributes()).getRequest();

        // 获取请求相关信息
        String ip = RequestUtil.getClientIp(request);
        // 限制访问次数
    }

}

