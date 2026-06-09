package com.movieus.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Rating;
import com.movieus.mapper.MovieMapper;
import com.movieus.mapper.RatingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingService extends ServiceImpl<RatingMapper, Rating> {

    private final MovieMapper movieMapper;

    public RatingService(MovieMapper movieMapper) {
        this.movieMapper = movieMapper;
    }

    /** 获取用户对某部电影的评分 */
    public Double getUserRating(Long userId, Long movieId) {
        Rating rating = lambdaQuery()
            .eq(Rating::getUserId, userId)
            .eq(Rating::getMovieId, movieId)
            .one();
        return rating != null ? rating.getScore() : null;
    }

    /** 评分并更新电影平均分 */
    @Transactional
    public void rate(Long userId, Long movieId, Double score) {
        // 删除旧评分（如果存在）
        lambdaUpdate()
            .eq(Rating::getUserId, userId)
            .eq(Rating::getMovieId, movieId)
            .remove();

        // 插入新评分
        Rating rating = new Rating();
        rating.setUserId(userId);
        rating.setMovieId(movieId);
        rating.setScore(score);
        save(rating);

        // 更新电影平均分
        Double avg = baseMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Rating>()
                .eq(Rating::getMovieId, movieId)
        ).stream().mapToDouble(Rating::getScore).average().orElse(0);

        movieMapper.update(null,
            new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<com.movieus.entity.Movie>()
                .eq(com.movieus.entity.Movie::getId, movieId)
                .set(com.movieus.entity.Movie::getAvgRating, Math.round(avg * 10.0) / 10.0)
        );
    }
}
