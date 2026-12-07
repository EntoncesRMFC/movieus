package com.movieus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieus.entity.Admin;

import org.apache.ibatis.annotations.Select;

public interface AdminMapper extends BaseMapper<Admin> {
    @Select("SELECT * FROM admin WHERE username = #{username}")
    Admin findByUsername(String username);
}
