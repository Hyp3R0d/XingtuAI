package com.xingtuai.controller;

import com.xingtuai.common.Result;
import com.xingtuai.dto.LoginDto;
import com.xingtuai.entity.User;
import com.xingtuai.service.UserService;
import com.xingtuai.vo.LoginVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Result login(@RequestBody LoginDto loginDto) {
        LoginVo loginVo = userService.login(loginDto);
        if (loginVo == null) {
            return Result.error("用户名或密码错误");
        }
        return Result.success(loginVo);
    }
    
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (userService.register(user)) {
            return Result.success("注册成功");
        }
        return Result.error("用户名已存在");
    }
    
    @GetMapping("/profile")
    public Result profile(@RequestParam Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }
}