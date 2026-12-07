package com.movieus.entity;

import lombok.Data;

@Data
public class MovieCategory {
    private Long id;
    private Long movieId;
    private Long categoryId;
}
