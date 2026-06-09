package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_behavior")
public class UserBehavior {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long movieId;
    private String behavior;      // view/click/search/play_complete
    private Integer duration;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
