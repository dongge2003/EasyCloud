package com.easycloud.common.result;

// 自定义业务异常类
public class BusinessException extends RuntimeException {

    private Integer code; //业务状态码

    public BusinessException(Integer code, String msg) {
        super(msg);
        this.code = code;
    }

    public BusinessException(ReturnCode returnCode) {
        super(returnCode.getMsg());
        this.code = returnCode.getCode();
    }

    public BusinessException(String msg) {
        super(msg);
        this.code = 500; //默认错误码
    }

    public Integer getCode() {
        return code;
    }
}
