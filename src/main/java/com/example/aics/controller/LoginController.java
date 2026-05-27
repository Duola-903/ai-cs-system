package com.example.aics.controller;

import com.example.aics.common.Result;
import com.example.aics.entity.CsUser;
import com.example.aics.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class LoginController {

    private final UserService userService;

    /**
     * 用户注册。
     */
    @PostMapping("/register")
    public Result<CsUser> register(@RequestParam String username, @RequestParam String password) {
        try {
            CsUser user = userService.register(username, password);
            user.setPassword(null);
            return Result.ok(user);
        } catch (IllegalStateException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("注册异常: {}", e.getMessage(), e);
            return Result.fail("注册失败");
        }
    }

    /**
     * 用户登录。
     */
    @PostMapping("/login")
    public Result<CsUser> login(@RequestParam String username, @RequestParam String password) {
        try {
            CsUser user = userService.login(username, password);
            user.setPassword(null);
            return Result.ok(user);
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("登录异常: {}", e.getMessage(), e);
            return Result.fail("登录失败");
        }
    }
}
