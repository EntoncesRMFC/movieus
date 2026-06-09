package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("movie_category")
public class MovieCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long movieId;
    private Long categoryId;
}
