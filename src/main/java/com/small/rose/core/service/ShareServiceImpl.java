package com.small.rose.core.service;

import com.small.rose.core.config.InitConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Project: code-share-demo
 * @Author: 张小菜
 * @Description: [ ShareServiceImpl ] 说明： 无
 * @Function: 功能描述： 无
 * @Date: 2026/5/12 周二 23:39
 * @Version: v1.0
 */

@Service
public class ShareServiceImpl implements ShareService{


    @Autowired
    private InitConfig initConfig ;

    private String uploadDir;

    private String textFilePath;

    // 文本读写锁，防止多线程覆盖
    private final Object textLock = new Object();

    @PostConstruct
    public void init() {
        uploadDir = initConfig.getUploadDir();
        textFilePath = initConfig.getTextFilePath();
    }

    public String uploadFile(MultipartFile file) throws IOException {
        // 防御路径遍历：仅保留文件名
        String safeName = Paths.get(file.getOriginalFilename()).getFileName().toString();
        Path target = Paths.get(uploadDir, safeName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return safeName;
    }

    public List<String> getFileList() {
        try (java.util.stream.Stream<Path> stream = Files.list(Paths.get(uploadDir))) {
            return stream.map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public void deleteFile(String name) throws IOException {
        String safeName = Paths.get(name).getFileName().toString();
        Files.deleteIfExists(Paths.get(uploadDir, safeName));
    }

    public void saveText(String content) {
        synchronized (textLock) {
            try {
                // JDK 8 兼容写法：替代 Files.writeString
                Files.write(Paths.get(textFilePath),
                        content.getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String loadText() {
        synchronized (textLock) {
            try {
                // JDK 8 兼容写法：替代 Files.readString
                byte[] bytes = Files.readAllBytes(Paths.get(textFilePath));
                return new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                return "";
            }
        }
    }
}
