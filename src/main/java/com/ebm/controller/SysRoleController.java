package com.ebm.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ebm.common.annotation.Log;
import com.ebm.common.result.PageResult;
import com.ebm.common.result.Result;
import com.ebm.dto.RoleQueryDTO;
import com.ebm.entity.SysRole;
import com.ebm.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @Operation(summary = "分页查询角色")
    @SaCheckPermission("system:role:list")
    @GetMapping("/page")
    public Result<PageResult<SysRole>> page(RoleQueryDTO query) {
        return Result.ok(roleService.pageList(query));
    }

    @Operation(summary = "全部角色列表")
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.ok(roleService.listAll());
    }

    @Operation(summary = "角色详情")
    @SaCheckPermission("system:role:query")
    @GetMapping("/{id}")
    public Result<SysRole> detail(@PathVariable Long id) {
        return Result.ok(roleService.getDetail(id));
    }

    @Log(title = "角色管理", businessType = 1)
    @Operation(summary = "新增角色")
    @SaCheckPermission("system:role:add")
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        roleService.addRole(role);
        return Result.ok();
    }

    @Log(title = "角色管理", businessType = 2)
    @Operation(summary = "修改角色")
    @SaCheckPermission("system:role:edit")
    @PutMapping
    public Result<Void> update(@RequestBody SysRole role) {
        roleService.updateRole(role);
        return Result.ok();
    }

    @Log(title = "角色管理", businessType = 3)
    @Operation(summary = "删除角色")
    @SaCheckPermission("system:role:remove")
    @DeleteMapping("/{ids}")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        roleService.deleteRoles(ids);
        return Result.ok();
    }

    @Log(title = "角色管理", businessType = 2)
    @Operation(summary = "分配菜单权限")
    @SaCheckPermission("system:role:edit")
    @PutMapping("/assignMenus")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> body) {
        Long roleId = Long.valueOf(body.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Long> menuIds = (List<Long>) body.get("menuIds");
        roleService.assignMenus(roleId, menuIds);
        return Result.ok();
    }
}
