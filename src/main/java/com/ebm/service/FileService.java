package com.ebm.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件服务接口
 */
public interface FileService {

    Map<String, Object> upload(MultipartFile file);

    List<Map<String, Object>> listFiles();

    void deleteFile(String fileName);
}
