package com.example.aics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aics.entity.CsUser;
import com.example.aics.mapper.CsUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class UserService {

    private final CsUserMapper userMapper;

    public CsUser register(String username, String password) {
        CsUser exist = userMapper.selectOne(
                new LambdaQueryWrapper<CsUser>()
                        .eq(CsUser::getUsername, username)
        );
        if (exist != null) {
            throw new IllegalStateException("用户名已存在");
        }

        CsUser user = new CsUser();
        user.setUsername(username);
        user.setPassword(hashPassword(password));
        userMapper.insert(user);
        return user;
    }

    public CsUser login(String username, String password) {
        CsUser user = userMapper.selectOne(
                new LambdaQueryWrapper<CsUser>()
                        .eq(CsUser::getUsername, username)
        );
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!user.getPassword().equals(hashPassword(password))) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return user;
    }

    public CsUser getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败");
        }
    }
}
