package com.easycloud.common.constant;

public class RedisKeys {
    public final static String VERIFICATION_KEY_PREFIX = "verification:email:";
    public final static long VERIFICATION_EXPIRES_TIME = 2L;

    public final static String FILE_LIST_KEY_PREFIX = "cache:file:list:";

    public final static String API_LIMIT_KEY_PREFIX = "api_limit_";


    public final static String CAPTCHA_KEY_PREFIX = "captcha:";
    public final static long CAPTCHA_EXPIRES_TIME = 2L;


}
