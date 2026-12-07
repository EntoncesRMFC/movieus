package com.movieus.service;

import com.movieus.mapper.FavoriteMapper;
import com.movieus.mapper.RatingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final FavoriteMapper favorites;
    private final RatingMapper ratings;

    @Transactional
    public boolean toggle(long user, long movie) {
        if (favorites.remove(user, movie) > 0) return false;
        favorites.add(user, movie);
        return true;
    }

    @Transactional
    public void rate(long user, long movie, double score) {
        ratings.rate(user, movie, score);
        ratings.refreshAverage(movie);
    }
}
