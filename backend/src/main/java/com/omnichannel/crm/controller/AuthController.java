package com.omnichannel.crm.controller;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.system.LoginDTO;
import com.omnichannel.crm.dto.system.RefreshTokenDTO;
import com.omnichannel.crm.service.AuthService;
import com.omnichannel.crm.vo.system.CaptchaVO;
import com.omnichannel.crm.vo.system.LoginVO;
import com.omnichannel.crm.vo.system.RouterVO;
import com.omnichannel.crm.vo.system.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "认证管理", description = "用户认证相关接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/getInfo")
    public Result<UserInfoVO> getInfo() {
        return Result.success(authService.getInfo());
    }

    @Operation(summary = "获取路由菜单")
    @GetMapping("/getRouters")
    public Result<List<RouterVO>> getRouters() {
        return Result.success(authService.getRouters());
    }

    @Operation(summary = "生成验证码")
    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha() {
        return Result.success(authService.captcha());
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refreshToken")
    public Result<LoginVO> refreshToken(@Valid @RequestBody RefreshTokenDTO dto) {
        return Result.success(authService.refreshToken(dto));
    }
}
