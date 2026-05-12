package com.small.rose.core.controller;

import com.small.rose.core.config.InitConfig;
import com.small.rose.core.service.ShareService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * @Project: code-generator
 * @Author: 张小菜
 * @Description: [ GeneratorController ] 说明： 无
 * @Function: 功能描述： 无
 * @Date: 2025/11/16 016 23:02
 * @Version: v1.0
 */

@Slf4j
@Controller
public class FileShareController {


    @Autowired
    private InitConfig initConfig ;
    @Autowired
    private ShareService shareService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("initialText", shareService.loadText());
        model.addAttribute("files", shareService.getFileList());
        return "index";
    }

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        Map<String, String> result = new HashMap<>();
        try {
            String fileName = shareService.uploadFile(file);
            result.put("status", "success");
            result.put("fileName", fileName);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/files")
    @ResponseBody
    public ResponseEntity<?> files() {
        return ResponseEntity.ok(shareService.getFileList());
    }

    @PostMapping("/files/{name}")
    @ResponseBody
    public ResponseEntity<Void> deleteFile(@PathVariable String name) throws IOException{
        shareService.deleteFile(name);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/text")
    @ResponseBody
    public ResponseEntity<Map<String, String>> saveText(@RequestBody Map<String, String> payload) {
        shareService.saveText(payload.getOrDefault("content", ""));
        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/download/{name}")
    public ResponseEntity<Resource> download(@PathVariable String name) throws IOException {
        // 安全路径校验：防止 ../ 越权访问
        Path basePath = Paths.get(initConfig.getUploadDir()).toAbsolutePath().normalize();
        Path filePath = basePath.resolve(name).normalize();
        if (!filePath.startsWith(basePath)) {
            return ResponseEntity.badRequest().build();
        }
        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists() && resource.isReadable()) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        }
        return ResponseEntity.notFound().build();
    }


}
