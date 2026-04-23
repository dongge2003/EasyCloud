package com.easycloud.common.advice;

import com.easycloud.common.result.BusinessException;
import com.easycloud.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@ControllerAdvice
@RestController
@Slf4j
public class GlobalExceptionHandlerAdvice {
    //处理自定义业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        //捕获业务异常并返回业务错误信息
        return Result.error(e.getCode(), e.getMessage());
    }

    //处理参数校验异常 @Valid / @Validated
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidException(MethodArgumentNotValidException e) {
        //中文注释：获取第一个校验失败信息返回前端
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.error(400, msg);
    }


    //处理所有未知异常（兜底）
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        //打印异常日志用于调试
        log.error("服务器发生异常: {}", e.getMessage());
        return Result.error(500, "服务器发生未知错误，请联系管理员");
    }
}
