package com.small.rose.core.config;


import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


/**
 * @Project: code-generator
 * @Author: 张小菜
 * @Description: [ TemplateConfig ] 说明： 无
 * @Function: 功能描述： 无
 * @Date: 2025/11/16 016 23:17
 * @Version: v1.0
 */

@Slf4j
@Data
@Configuration
public class InitConfig {

    @Value("${app.upload-dir}")
    private String uploadDir;
    @Value("${app.text-file}")
    private String textFilePath;


    @PostConstruct
    public void init() {
        new File(uploadDir).mkdirs();
        Path textPath = Paths.get(textFilePath);
        if (!Files.exists(textPath)) {
            try {
                Files.createFile(textPath);
            } catch (IOException ignored) {
                log.info("Ignored exception ");
            }
        }
    }

}
