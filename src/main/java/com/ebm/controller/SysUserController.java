package com.ebm.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ebm.common.annotation.Log;
import com.ebm.common.result.PageResult;
import com.ebm.common.result.Result;
import com.ebm.dto.UserQueryDTO;
import com.ebm.entity.SysUser;
import com.ebm.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @Operation(summary = "分页查询用户")
    @SaCheckPermission("system:user:list")
    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(UserQueryDTO query) {
        return Result.ok(userService.pageList(query));
    }

    @Operation(summary = "用户详情")
    @SaCheckPermission("system:user:query")
    @GetMapping("/{id}")
    public Result<SysUser> detail(@PathVariable Long id) {
        return Result.ok(userService.getDetail(id));
    }

    @Log(title = "用户管理", businessType = 1)
    @Operation(summary = "新增用户")
    @SaCheckPermission("system:user:add")
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        userService.addUser(user);
        return Result.ok();
    }

    @Log(title = "用户管理", businessType = 2)
    @Operation(summary = "修改用户")
    @SaCheckPermission("system:user:edit")
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        userService.updateUser(user);
        return Result.ok();
    }

    @Log(title = "用户管理", businessType = 3)
    @Operation(summary = "删除用户")
    @SaCheckPermission("system:user:remove")
    @DeleteMapping("/{ids}")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        userService.deleteUsers(ids);
        return Result.ok();
    }

    @Log(title = "用户管理", businessType = 2)
    @Operation(summary = "重置密码")
    @SaCheckPermission("system:user:edit")
    @PutMapping("/resetPwd")
    public Result<Void> resetPwd(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        String password = body.get("password") != null ? body.get("password").toString() : null;
        userService.resetPassword(id, password);
        return Result.ok();
    }

    @Log(title = "用户管理", businessType = 2)
    @Operation(summary = "修改状态")
    @SaCheckPermission("system:user:edit")
    @PutMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Integer status = Integer.valueOf(body.get("status").toString());
        userService.changeStatus(id, status);
        return Result.ok();
    }

    @Log(title = "用户管理", businessType = 5)
    @Operation(summary = "导出用户")
    @SaCheckPermission("system:user:export")
    @GetMapping("/export")
    public void export(HttpServletResponse response, UserQueryDTO query) {
        userService.exportUsers(response, query);
    }

    @Log(title = "用户管理", businessType = 6)
    @Operation(summary = "导入用户")
    @SaCheckPermission("system:user:import")
    @PostMapping("/import")
    public Result<Void> importData(@RequestParam("file") MultipartFile file) {
        userService.importUsers(file);
        return Result.ok();
    }
}
