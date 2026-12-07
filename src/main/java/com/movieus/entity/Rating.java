package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Rating {
    private Long id;
    private Long userId;
    private Long movieId;
    private Double score;         // 1-5分
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
