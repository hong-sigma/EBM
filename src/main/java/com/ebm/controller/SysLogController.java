package com.ebm.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ebm.common.annotation.Log;
import com.ebm.common.result.PageResult;
import com.ebm.common.result.Result;
import com.ebm.dto.LogQueryDTO;
import com.ebm.entity.SysLog;
import com.ebm.service.SysLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志控制器
 */
@Tag(name = "操作日志")
@RestController
@RequestMapping("/monitor/log")
@RequiredArgsConstructor
public class SysLogController {

    private final SysLogService logService;

    @Operation(summary = "分页查询日志")
    @SaCheckPermission("monitor:log:list")
    @GetMapping("/page")
    public Result<PageResult<SysLog>> page(LogQueryDTO query) {
        return Result.ok(logService.pageList(query));
    }

    @Log(title = "操作日志", businessType = 3)
    @Operation(summary = "删除日志")
    @SaCheckPermission("monitor:log:remove")
    @DeleteMapping("/{ids}")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        logService.deleteLogs(ids);
        return Result.ok();
    }

    @Log(title = "操作日志", businessType = 3)
    @Operation(summary = "清空日志")
    @SaCheckPermission("monitor:log:remove")
    @DeleteMapping("/clean")
    public Result<Void> clean() {
        logService.cleanLogs();
        return Result.ok();
    }
}
