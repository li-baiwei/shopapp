package com.example.shopapp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shopapp.common.Result;
import com.example.shopapp.entity.User;
import com.example.shopapp.service.UserService;
import com.example.shopapp.util.JWTUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername());
        User existUser = userService.getOne(wrapper);
        if (existUser != null) return Result.failure("用户名已存在");
        user.setFlag(0);
        userService.save(user);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername()).eq("password", user.getPassword());
        User loginUser = userService.getOne(wrapper);
        if (loginUser == null) return Result.failure("用户名或密码错误");
        String token = JWTUtils.createToken(loginUser.getUserId(), loginUser.getUsername());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", loginUser.getUserId());
        data.put("username", loginUser.getUsername());
        return Result.success(data);
    }

    @GetMapping("/findAllUser")
    public Result<List<User>> findAllUser() {
        return Result.success(userService.list());
    }

    @GetMapping("/findUserInfo")
    public Result<User> findUserInfo(@RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @GetMapping("/checkTokenStatus")
    public Result<Boolean> checkTokenStatus(@RequestHeader("token") String token) {
        boolean expired = JWTUtils.isJwtExpired(token);
        return Result.success(!expired);
    }
}
