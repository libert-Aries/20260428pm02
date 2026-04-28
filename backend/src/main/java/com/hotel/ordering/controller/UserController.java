package com.hotel.ordering.controller;

import com.hotel.ordering.common.Result;
import com.hotel.ordering.entity.User;
import com.hotel.ordering.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody User user) {
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) {
            return Result.error("用户名或密码错误");
        }
        loginUser.setPassword(null);
        return Result.success(loginUser);
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        User registeredUser = userService.register(user);
        if (registeredUser == null) {
            return Result.error("用户名已存在");
        }
        registeredUser.setPassword(null);
        return Result.success("注册成功", registeredUser);
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @GetMapping
    public Result<List<User>> list() {
        List<User> users = userService.list();
        users.forEach(user -> user.setPassword(null));
        return Result.success(users);
    }

    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            User existingUser = userService.getById(id);
            if (existingUser != null) {
                user.setPassword(existingUser.getPassword());
            }
        }
        boolean success = userService.updateById(user);
        if (success) {
            return Result.success("更新成功", user);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}