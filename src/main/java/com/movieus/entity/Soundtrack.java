package com.movieus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("soundtrack")
public class Soundtrack {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long movieId;
    private String title;
    private String artist;
    private String audioUrl;
    private String coverUrl;
}
