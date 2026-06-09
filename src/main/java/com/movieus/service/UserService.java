package com.movieus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.User;
import com.movieus.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    private final PasswordEncoder passwordEncoder;

    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /** 注册 */
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (lambdaQuery().eq(User::getUsername, user.getUsername()).count() > 0) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    /** 根据用户名查找 */
    public User findByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }
}
