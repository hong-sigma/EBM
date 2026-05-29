package com.ebm.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.ebm.common.exception.BusinessException;
import com.ebm.config.UploadConfig;
import com.ebm.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Paths;
import java.util.*;

/**
 * 文件服务实现
 */
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final UploadConfig uploadConfig;

    @Override
    public Map<String, Object> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String ext = FileUtil.extName(originalName);
        String dateDir = DateUtil.format(new Date(), "yyyy/MM/dd");
        String newName = IdUtil.simpleUUID() + (StrUtil.isNotBlank(ext) ? "." + ext : "");

        File dir = FileUtil.mkdir(Paths.get(uploadConfig.getPath(), dateDir).toString());
        File dest = new File(dir, newName);
        try {
            file.transferTo(dest);
        } catch (Exception e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("fileName", newName);
        result.put("originalName", originalName);
        result.put("url", "/uploads/" + dateDir + "/" + newName);
        result.put("size", file.getSize());
        result.put("uploadTime", DateUtil.now());
        return result;
    }

    @Override
    public List<Map<String, Object>> listFiles() {
        File root = FileUtil.mkdir(uploadConfig.getPath());
        List<Map<String, Object>> list = new ArrayList<>();
        collectFiles(root, root.getAbsolutePath(), list);
        list.sort((a, b) -> String.valueOf(b.get("uploadTime")).compareTo(String.valueOf(a.get("uploadTime"))));
        return list;
    }

    @Override
    public void deleteFile(String fileName) {
        File root = new File(uploadConfig.getPath());
        File target = findFile(root, fileName);
        if (target == null || !target.exists()) {
            throw new BusinessException("文件不存在");
        }
        FileUtil.del(target);
    }

    private void collectFiles(File dir, String rootPath, List<Map<String, Object>> list) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                collectFiles(f, rootPath, list);
            } else {
                Map<String, Object> item = new HashMap<>();
                String relative = f.getAbsolutePath().substring(rootPath.length()).replace("\\", "/");
                item.put("fileName", f.getName());
                item.put("url", "/uploads" + relative);
                item.put("size", f.length());
                item.put("uploadTime", DateUtil.formatDateTime(new Date(f.lastModified())));
                list.add(item);
            }
        }
    }

    private File findFile(File dir, String fileName) {
        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                File found = findFile(f, fileName);
                if (found != null) {
                    return found;
                }
            } else if (f.getName().equals(fileName)) {
                return f;
            }
        }
        return null;
    }
}
