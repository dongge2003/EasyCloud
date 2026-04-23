package com.easycloud.common.utils;

import com.github.junrar.Junrar;
import com.github.junrar.exception.RarException;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.sevenz.SevenZMethod;
import org.apache.commons.compress.archivers.sevenz.SevenZMethodConfiguration;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.utils.IOUtils;

import java.io.*;
import java.util.Locale;

public class UnzipUtil {

    /**
     * 解压入口方法：根据文件后缀自动选择解压方式
     * @param filePath 压缩文件路径
     * @return 解压后的文件夹路径
     */
    public static String extract(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("文件不存在：" + filePath);
        }

        String lower = filePath.toLowerCase(Locale.ROOT);
        String outDir = file.getParent() + File.separator +
                file.getName().substring(0, file.getName().lastIndexOf(".")) + "_unzip";

        File outFolder = new File(outDir);
        if (!outFolder.exists()) outFolder.mkdirs();

        if (lower.endsWith(".zip")) {
            extractZip(file, outFolder);
        } else if (lower.endsWith(".rar")) {
            extractRar(file, outFolder);
        } else if (lower.endsWith(".7z")) {
            extract7z(file, outFolder);
        } else if (lower.endsWith(".tar")) {
            extractTar(file, outFolder);
        } else {
            throw new IllegalArgumentException("不支持的格式：" + filePath);
        }

        return outDir;
    }

    /**
     * 有密码的解压方法：支持 ZIP / 7Z
     * @param filePath 压缩文件路径
     * @param password 密码
     * @return 解压后的文件夹路径
     */
    public static String extractWithPassword(String filePath, String password) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("文件不存在：" + filePath);
        }

        String lower = filePath.toLowerCase(Locale.ROOT);
        String outDir = file.getParent() + File.separator +
                file.getName().substring(0, file.getName().lastIndexOf(".")) + "_unzip";

        File outFolder = new File(outDir);
        if (!outFolder.exists()) outFolder.mkdirs();

        if (lower.endsWith(".zip")) {
            extractZipWithPassword(file, outFolder, password);
        } else if (lower.endsWith(".7z")) {
            extract7zWithPassword(file, outFolder, password);
        } else if (lower.endsWith(".rar")) {
            // junrar 不支持 rar5 密码
            throw new UnsupportedOperationException("当前不支持带密码的 RAR 解压");
        } else {
            throw new IllegalArgumentException("不支持的格式：" + filePath);
        }

        return outDir;
    }



    /**
     * 判断压缩包是否需要密码（仅对 zip / 7z 进行判断，rar 无法提前判断）
     * @param filePath 压缩文件路径
     * @return 是否需要密码
     */
    public static boolean isEncrypted(String filePath) throws Exception {
        String lower = filePath.toLowerCase(Locale.ROOT);

        if (lower.endsWith(".zip")) {
            return checkZipEncrypted(new File(filePath));
        }
        if (lower.endsWith(".7z")) {
            return check7zEncrypted(new File(filePath));
        }

        // rar/tar 无法提前检测是否加密，这里返回 false
        return false;
    }


    /* ================= ZIP 解压 ================= */
    private static void extractZip(File zipFile, File outDir) throws Exception {
        try (InputStream is = new FileInputStream(zipFile);
             ArchiveInputStream ais = new ArchiveStreamFactory()
                     .createArchiveInputStream("zip", is)) {

            ArchiveEntry entry;
            while ((entry = ais.getNextEntry()) != null) {

                if (!ais.canReadEntryData(entry)) continue;

                File outFile = new File(outDir, entry.getName());

                if (entry.isDirectory()) {
                    outFile.mkdirs();
                    continue;
                }

                outFile.getParentFile().mkdirs();
                try (OutputStream os = new FileOutputStream(outFile)) {
                    IOUtils.copy(ais, os);
                }
            }
        }
    }

    /* ZIP 带密码解压 */
    private static void extractZipWithPassword(File zipFile, File outDir, String password) throws ZipException {
        ZipFile zf = new ZipFile(zipFile);
        if (zf.isEncrypted()) {
            zf.setPassword(password.toCharArray());
        }
        zf.extractAll(outDir.getAbsolutePath());
    }

    /* 检查 ZIP 是否加密 */
    private static boolean checkZipEncrypted(File zipFile) throws IOException, ArchiveException {
        try (InputStream is = new FileInputStream(zipFile);
             ArchiveInputStream ais = new ArchiveStreamFactory()
                     .createArchiveInputStream("zip", is)) {

            ZipArchiveEntry entry;
            while ((entry = (ZipArchiveEntry) ais.getNextEntry()) != null) {
                if (entry.getGeneralPurposeBit().usesEncryption()) {
                    return true;
                }
            }
        }
        return false;
    }


    /* ================= RAR 解压 ================= */
    private static void extractRar(File rarFile, File outDir) throws IOException, RarException {
        // junrar 自动处理 rar 解压
        Junrar.extract(rarFile, outDir);
    }


    /* ================= 7Z 解压 ================= */
    private static void extract7z(File file, File outDir) throws Exception {
        try (SevenZFile sevenZFile = new SevenZFile(file)) {
            SevenZArchiveEntry entry;

            while ((entry = sevenZFile.getNextEntry()) != null) {
                File outFile = new File(outDir, entry.getName());
                if (entry.isDirectory()) {
                    outFile.mkdirs();
                    continue;
                }

                outFile.getParentFile().mkdirs();

                byte[] buffer = new byte[(int) entry.getSize()];
                sevenZFile.read(buffer, 0, buffer.length);

                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    fos.write(buffer);
                }
            }
        }
    }

    /* 7Z 带密码解压 */
    private static void extract7zWithPassword(File file, File outDir, String password) throws Exception {
        // 使用带密码构造 SevenZFile
        SevenZFile sevenZFile = new SevenZFile(file, password.toCharArray());

        SevenZArchiveEntry entry;
        while ((entry = sevenZFile.getNextEntry()) != null) {

            File outFile = new File(outDir, entry.getName());
            if (entry.isDirectory()) {
                outFile.mkdirs();
                continue;
            }

            outFile.getParentFile().mkdirs();

            byte[] content = new byte[(int) entry.getSize()];
            sevenZFile.read(content, 0, content.length);

            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(content);
            }
        }

        sevenZFile.close();
    }

    /* 检查 7Z 是否加密 */
    private static boolean check7zEncrypted(File file) throws IOException {
        // SevenZFile 在打开加密的 7z 时可能抛出异常（如果需要密码），
        // 但通常可以通过读取每个 entry 的 content methods 来判断是否使用了 AES 加密
        try (SevenZFile sevenZFile = new SevenZFile(file)) {
            SevenZArchiveEntry entry;
            while ((entry = sevenZFile.getNextEntry()) != null) {
                // 获取条目的 content methods（可能为 null）
                Iterable<? extends SevenZMethodConfiguration> methods = entry.getContentMethods();
                if (methods == null) {
                    continue;
                }
                for (SevenZMethodConfiguration cfg : methods) {
                    if (cfg == null) continue;
                    SevenZMethod method = cfg.getMethod();
                    if (method == null) continue;
                    // 直接判断枚举是否为 AES256SHA256（Commons Compress 提供该枚举）
                    if (method == SevenZMethod.AES256SHA256) {
                        return true;
                    }
                    // 兜底：通过名字判断是否包含 aes（兼容不同版本）
                    String mname = method.name().toLowerCase(Locale.ROOT);
                    if (mname.contains("aes")) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            // 如果打开时就因为需要密码抛出异常，也可以视为“加密”
            // 这里不吞掉异常，调用方可据此判断或记录日志；若想统一返回 true 可改为 return true。
            throw e;
        }
        return false;
    }


    /* ================= TAR 解压 ================= */
    private static void extractTar(File tarFile, File outDir) throws Exception {
        try (InputStream is = new FileInputStream(tarFile);
             ArchiveInputStream ais = new ArchiveStreamFactory()
                     .createArchiveInputStream("tar", is)) {

            ArchiveEntry entry;
            while ((entry = ais.getNextEntry()) != null) {

                File outFile = new File(outDir, entry.getName());

                if (entry.isDirectory()) {
                    outFile.mkdirs();
                    continue;
                }

                outFile.getParentFile().mkdirs();

                try (OutputStream os = new FileOutputStream(outFile)) {
                    IOUtils.copy(ais, os);
                }
            }
        }
    }
}
