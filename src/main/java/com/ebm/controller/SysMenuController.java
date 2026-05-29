package com.ebm.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ebm.common.annotation.Log;
import com.ebm.common.result.Result;
import com.ebm.entity.SysMenu;
import com.ebm.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @Operation(summary = "菜单树列表")
    @SaCheckPermission("system:menu:list")
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree(SysMenu query) {
        return Result.ok(menuService.listTree(query));
    }

    @Operation(summary = "当前用户菜单树")
    @GetMapping("/userTree")
    public Result<List<SysMenu>> userTree() {
        return Result.ok(menuService.listTreeByUser());
    }

    @Operation(summary = "菜单详情")
    @SaCheckPermission("system:menu:query")
    @GetMapping("/{id}")
    public Result<SysMenu> detail(@PathVariable Long id) {
        return Result.ok(menuService.getDetail(id));
    }

    @Log(title = "菜单管理", businessType = 1)
    @Operation(summary = "新增菜单")
    @SaCheckPermission("system:menu:add")
    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuService.addMenu(menu);
        return Result.ok();
    }

    @Log(title = "菜单管理", businessType = 2)
    @Operation(summary = "修改菜单")
    @SaCheckPermission("system:menu:edit")
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu menu) {
        menuService.updateMenu(menu);
        return Result.ok();
    }

    @Log(title = "菜单管理", businessType = 3)
    @Operation(summary = "删除菜单")
    @SaCheckPermission("system:menu:remove")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return Result.ok();
    }
}
