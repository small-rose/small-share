package com.small.rose.core.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Project: code-share-demo
 * @Author: 张小菜
 * @Description: [ ShareService ] 接口说明： 无
 * @Function: 功能描述： 无
 * @Date: 2026/5/12 周二 23:39
 * @Version: v1.0
 */
public interface ShareService {
    /**
     * 加载文本内容的方法
     * 该方法用于从某个数据源获取文本内容
     *
     * @return 返回加载的文本内容，以String形式返回
     */
    String loadText();


    /**
     * 获取文件列表的方法
     *
     * @return 返回一个包含文件名的字符串列表
     *         如果没有文件，则可能返回空列表
     */
    List<String> getFileList();

    /**
     * 上传文件的方法
     * @param file MultipartFile类型的文件对象，用于接收上传的文件
     * @return 返回String类型，可能是文件上传后的路径或状态信息
     */
    String uploadFile(MultipartFile file) throws IOException;

    /**
     * 删除指定名称的文件
     * @param name 要删除的文件名称
     */
    void deleteFile(String name) throws IOException;

    /**
     * 保存文本内容的方法
     * @param content 需要保存的文本内容字符串
     */
    void saveText(String content);
}
