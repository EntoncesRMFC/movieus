package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("movie")
public class Movie {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private String videoUrl;
    private String director;
    private String actors;
    private Integer releaseYear;
    private String region;
    private Integer duration;
    private Long viewCount;
    private Double avgRating;
    private Integer status;       // 1上架 0下架
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
