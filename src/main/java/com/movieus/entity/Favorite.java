package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Favorite {
    private Long id;
    private Long userId;
    private Long movieId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
