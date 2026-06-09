package com.movieus.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Admin;
import com.movieus.mapper.AdminMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService extends ServiceImpl<AdminMapper, Admin> {

    private final PasswordEncoder passwordEncoder;

    public AdminService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /** 管理员登录验证 */
    public boolean login(String username, String rawPassword) {
        Admin admin = lambdaQuery().eq(Admin::getUsername, username).one();
        if (admin == null) return false;
        return passwordEncoder.matches(rawPassword, admin.getPassword());
    }

    /** 根据用户名查找 */
    public Admin findByUsername(String username) {
        return lambdaQuery().eq(Admin::getUsername, username).one();
    }
}
