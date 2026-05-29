package com.ebm.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ebm.common.annotation.Log;
import com.ebm.common.result.Result;
import com.ebm.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件管理控制器
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Log(title = "文件管理", businessType = 1)
    @Operation(summary = "上传文件")
    @SaCheckPermission("file:upload:add")
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        return Result.ok(fileService.upload(file));
    }

    @Operation(summary = "文件列表")
    @SaCheckPermission("file:upload:list")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(fileService.listFiles());
    }

    @Log(title = "文件管理", businessType = 3)
    @Operation(summary = "删除文件")
    @SaCheckPermission("file:upload:remove")
    @DeleteMapping("/{fileName}")
    public Result<Void> delete(@PathVariable String fileName) {
        fileService.deleteFile(fileName);
        return Result.ok();
    }
}
