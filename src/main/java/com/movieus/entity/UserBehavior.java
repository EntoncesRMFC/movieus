package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserBehavior {
    private Long id;
    private Long userId;
    private Long movieId;
    private String behavior;      // view/click/search/play_complete
    private Integer duration;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
