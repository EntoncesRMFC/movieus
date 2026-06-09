package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("admin")
public class Admin {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private Integer role;         // 1普通管理员 2超级管理员
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
