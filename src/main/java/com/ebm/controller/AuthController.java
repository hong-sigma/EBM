package com.ebm.controller;

import com.ebm.common.result.Result;
import com.ebm.dto.LoginDTO;
import com.ebm.service.AuthService;
import com.ebm.vo.LoginVO;
import com.ebm.vo.RouterVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 认证控制器
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.ok(authService.login(loginDTO));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<LoginVO> info() {
        return Result.ok(authService.getUserInfo());
    }

    @Operation(summary = "获取动态路由")
    @GetMapping("/routers")
    public Result<List<RouterVO>> routers() {
        return Result.ok(authService.getRouters());
    }
}
