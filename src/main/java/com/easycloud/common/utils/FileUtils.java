package com.easycloud.common.utils;

import com.easycloud.common.config.FileCategoryProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

@Component
public class FileUtils {


    /**
     * 获取文件的后缀名
     *
     * @param fileName 文件名
     * @return 文件后缀名，不包含点符号
     */
    public static String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1);
        }
        return ""; // 如果没有找到后缀，返回空字符串
    }

    /**
     * 删除指定路径的文件
     *
     * @param filePath 要删除的文件路径
     */
    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        try {
            Path path = Paths.get(filePath);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new RuntimeException("删除文件失败: " + filePath, e);
        }
    }


    /**
     * 复制文件到目标位置
     * @param sourceFile 源文件
     * @param destFile 目标文件
     * @throws IOException 当复制过程中发生IO异常时抛出
     */
    public void copyFile(File sourceFile, File destFile) throws IOException {
        try (InputStream in = new FileInputStream(sourceFile);
             FileOutputStream out = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
    }

    // 默认缓冲区大小
    private static final int BUFFER_SIZE = 4096;

    /**
     * 计算文件MD5
     *
     * @param targetFile 目标文件
     * @return {@link String }
     */
    public static String calculateFileMD5(File targetFile) {
        if (targetFile == null || !targetFile.exists() || !targetFile.isFile()) {
            System.err.println("错误：目标文件不存在或不是一个有效的文件。");
            return null;
        }

        try (FileInputStream fis = new FileInputStream(targetFile)) {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            byte[] digest = md.digest();

            // 将字节数组转换为十六进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (IOException | java.security.NoSuchAlgorithmException e) {
            System.err.println("计算文件MD5过程中发生错误: " + e.getMessage());
            return null;
        }
    }


}