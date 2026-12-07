package com.movieus.entity;

import lombok.Data;

@Data
public class Soundtrack {
    private Long id;
    private Long movieId;
    private String title;
    private String artist;
    private String audioUrl;
    private String coverUrl;
}
