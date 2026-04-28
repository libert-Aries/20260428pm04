package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.entity.SysUser;
import com.hotel.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private SysUserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return Result.error("用户名或密码不能为空");
        }

        SysUser user = userService.login(username, password);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("role", user.getRole());
        result.put("token", "token_" + user.getId() + "_" + System.currentTimeMillis());

        return Result.success("登录成功", result);
    }

    @GetMapping("/user/info")
    public Result<SysUser> getUserInfo(@RequestHeader(value = "token", required = false) String token) {
        if (token == null || !token.startsWith("token_")) {
            return Result.error(401, "未登录");
        }
        String[] parts = token.split("_");
        if (parts.length < 2) {
            return Result.error(401, "token无效");
        }
        Long userId = Long.parseLong(parts[1]);
        SysUser user = userService.getById(userId);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }
}
