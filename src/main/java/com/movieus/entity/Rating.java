package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("rating")
public class Rating {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long movieId;
    private Double score;         // 1-5分
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
