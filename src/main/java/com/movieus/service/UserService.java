package com.movieus.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.User;
import com.movieus.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {
    private final PasswordEncoder passwordEncoder;

    public boolean register(User user) {
        if (findByUsername(user.getUsername()) != null) return false;
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    public User findByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }
}
