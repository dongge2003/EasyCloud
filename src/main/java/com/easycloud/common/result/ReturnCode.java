package com.easycloud.common.result;

public enum ReturnCode {

    // 系统状态码
    RC200(200, "ok"),
    RC400(400, "请求失败，参数错误，请检查后重试。"),
    RC404(404, "未找到您请求的资源。"),
    RC405(405, "请求方式错误，请检查后重试。"),
    RC500(500, "操作失败，服务器繁忙或服务器错误，请稍后再试。"),

    //用户
    RC1001(1001, "未登录，请先登录"),
    RC1002(1002, "token 无效，请重新登录"),
    RC1003(1003, "用户不存在"),
    RC1004(1004, "密码错误"),
    RC1005(1005, "用户已存在"),
    RC1006(1006, "验证码发送失败"),
    RC1007(1007, "没有发送验证码"),
    RC1008(1008, "验证码已经过期"),
    RC1009(1009, "验证码不正确"),
    RC10010(10010,"token解析失败"),

    //文件
    RC2000(2000,"上传文件不能为空" ),
    RC2001(2001, "文件夹不能重命名"),
    RC2002(2002, "同级目录下已存在同名文件"),
    RC2003(2003,"解压文件需要密码"),
    RC2004(2004,"解压失败"),
    RC2005(2005,"上传文件已经存在"),

    //分享
    RC3000(3000, "提取码错误"),

    //上传
    RC4000(4000,"上传分片错误"),
    ;




    // 自定义状态码
    private final int code;

    // 自定义描述
    private final String msg;

    ReturnCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
