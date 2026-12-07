package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Admin {
    private Long id;
    private String username;
    private String password;
    private Integer role;         // 1普通管理员 2超级管理员
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
