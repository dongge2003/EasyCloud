package com.easycloud.common.check;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

/**
 * 文件上传路径配置及环境校验（跨平台增强）
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "file")
@ConditionalOnProperty(name = "storage.type", havingValue = "local")
public class LocalStorageCheck implements InitializingBean {

    /**
     * 文件上传目录
     */
    @Value("${storage.local.upload-dir}")
    private String uploadDir;

    private static final String OS_NAME = System.getProperty("os.name").toLowerCase(Locale.ROOT);

    @Override
    public void afterPropertiesSet() throws Exception {
        // 在属性设置完毕后，进行环境校验
        validateUploadPath();
    }

    /**
     * 根据操作系统校验 uploadDir 的格式
     */
    private void validateUploadPath() {
        if (uploadDir == null || uploadDir.trim().isEmpty()) {
            throw new IllegalStateException("配置项 'file.upload-dir' 不能为空！");
        }

        // 1. 判断当前是否为 Linux/Unix 操作系统
        if (OS_NAME.contains("linux") || OS_NAME.contains("unix")) {
            checkOnUnixLikeSystem();
        }
        // 2. 判断当前是否为 Windows 操作系统
        else if (OS_NAME.contains("windows")) {
            checkOnWindowsSystem();
        }
        // 3. 其他操作系统
        else {
            log.warn("当前操作系统为：{}，跳过上传路径格式校验。", OS_NAME);
        }
    }

    /**
     * Linux/Unix 环境校验：确保不包含 Windows 盘符
     */
    private void checkOnUnixLikeSystem() {
        log.info("当前操作系统：Linux/Unix");

        // 匹配：以单个字母开头，后面跟冒号和斜杠/反斜杠 (e.g., D:/, C:\)
        // 这是一个典型的 Windows 盘符格式
        if (uploadDir.matches("^[a-zA-Z]:[/\\\\].*")) {
            String errorMessage = String.format(
                    "\n\n🚨🚨🚨 配置错误：Linux/Unix 环境校验失败 🚨🚨🚨" +
                            "\n\n项目当前运行在 **Linux/Unix** 系统上，但配置项 `file.upload-dir` 的值 **[%s]**" +
                            " 包含了 Windows 风格的盘符（例如 C: 或 D:）。" +
                            "\n\n请修改配置为 Linux 路径（例如 `/opt/wangpan_files/`）。" +
                            "\n\n🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨\n",
                    uploadDir
            );
            log.error(errorMessage);
            throw new IllegalStateException(errorMessage);
        }
        log.info("Linux/Unix 环境校验成功，上传目录配置为：{}", uploadDir);
    }

    /**
     * Windows 环境校验：确保包含盘符或相对路径，但不应是孤立的 /opt/ 这种 Linux 绝对路径
     */
    private void checkOnWindowsSystem() {
        log.info("当前操作系统：Windows");

        // 匹配：以 / 开头，且不包含盘符的路径 (e.g., /opt/wangpan_files/)
        // 在 Windows 上，这种路径会被解析为相对路径，行为不确定，应强制使用带盘符的绝对路径。
        if (uploadDir.startsWith("/") && !uploadDir.matches("^[a-zA-Z]:[/\\\\].*")) {
            String errorMessage = String.format(
                    "\n\n🚨🚨🚨 配置错误：Windows 环境校验失败 🚨🚨🚨" +
                            "\n\n项目当前运行在 **Windows** 系统上，但配置项 `file.upload-dir` 的值 **[%s]**" +
                            " 是一个 Linux 绝对路径格式。在 Windows 上，请使用带盘符的绝对路径（例如 `D:/wangpan_files/`）。" +
                            "\n\n请修改配置以确保路径正确解析。" +
                            "\n\n🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨\n",
                    uploadDir
            );
            log.error(errorMessage);
            // 这里可以根据业务需要决定是否抛出异常。为了安全起见，我们选择终止。
            throw new IllegalStateException(errorMessage);
        }
        log.info("Windows 环境校验通过，上传目录配置为：{}", uploadDir);
    }

    // 供其他 Service 使用的 Getter
    public String getBASE_PATH() {
        return uploadDir;
    }
}
