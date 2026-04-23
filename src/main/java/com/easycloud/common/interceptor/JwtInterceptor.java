package com.easycloud.common.interceptor;

import com.easycloud.common.context.UserContext;
import com.easycloud.common.result.BusinessException;
import com.easycloud.common.result.ReturnCode;
import com.easycloud.common.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

//        // ✅ 放行预检请求
//        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
//            return true;
//        }


        String token = request.getHeader("Authorization");

        if (token == null || token.isEmpty()) {
            throw new BusinessException(ReturnCode.RC1001);
        }

        Long userId = jwtUtil.parseToken(token);
        if (userId == null) {
            response.setStatus(401);
            return false;
        }

        // 放入 ThreadLocal
        UserContext.setUserId(userId);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 防止内存泄漏
        UserContext.clear();
    }
}


