package com.easycloud.common.check;

import com.easycloud.file.mapper.FileInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 启动时数据库连接校验器
 */
@Slf4j
@Component
public class DatabaseCheck implements CommandLineRunner {

    private final FileInfoMapper fileInfoMapper;
    private final StringRedisTemplate redisTemplate;

    // 注入 FileMapper，确保它已经被 Spring 容器正确创建（依赖于数据源）
    public DatabaseCheck(FileInfoMapper fileMapper, StringRedisTemplate redisTemplate) {
        this.fileInfoMapper = fileMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            log.info("开始执行数据库连接性检查...");

            Integer result = fileInfoMapper.connectionCheck();

            if (result != null && result.equals(1)) {
                log.info("数据库连接校验成功！数据源配置和连接都可用");
            } else {
                // 理论上不会走到这里，除非 SELECT 1 返回非 1 的结果，但这很少发生。
                throw new RuntimeException("数据库返回结果异常，连接可能存在问题。");
            }
        } catch (Exception e) {
            log.error("❌❌❌ 致命错误：数据库连接校验失败！ ❌❌❌");
            log.error("错误详情: {}", e.getMessage());
            log.error("请检查数据库配置（URL, 用户名, 密码）和网络连接。");

            // 2. 终止应用启动
            // 抛出异常即可阻止 Spring Application Context 完成初始化。
            // Spring Boot 会捕获这个异常并优雅地退出。
            throw e;
        }


        try {
            log.info("开始执行redis连接性检查...");
            redisTemplate.opsForValue().set("test","test");
            log.info("redis连接校验成功！数据源配置和连接都可用");

        }catch (Exception e){
            log.error("❌❌❌ 致命错误：redis连接校验失败！ ❌❌❌");
            log.error("错误详情: {}", e.getMessage());
            log.error("请检查redis配置（URL, 用户名, 密码）和网络连接。");
        }

    }
}
