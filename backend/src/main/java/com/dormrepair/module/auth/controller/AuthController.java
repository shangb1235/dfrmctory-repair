package com.dormrepair.module.auth.controller;

import com.dormrepair.common.Result;
import com.dormrepair.module.auth.dto.LoginDTO;
import com.dormrepair.module.auth.dto.RegisterDTO;
import com.dormrepair.module.auth.entity.User;
import com.dormrepair.module.auth.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "用户认证")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.ok(authService.login(loginDTO));
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO registerDTO) {
        return Result.ok(authService.register(registerDTO));
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/me")
    public Result<?> currentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        User user = authService.getCurrentUser(userId);
        user.setPassword(null);
        return Result.ok(user);
    }
}
