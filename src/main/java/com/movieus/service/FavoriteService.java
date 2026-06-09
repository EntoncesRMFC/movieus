package com.movieus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Favorite;
import com.movieus.entity.Movie;
import com.movieus.mapper.FavoriteMapper;
import com.movieus.mapper.MovieMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService extends ServiceImpl<FavoriteMapper, Favorite> {

    private final MovieMapper movieMapper;

    public FavoriteService(MovieMapper movieMapper) {
        this.movieMapper = movieMapper;
    }

    /** 是否已收藏 */
    public boolean isFavorited(Long userId, Long movieId) {
        return lambdaQuery()
            .eq(Favorite::getUserId, userId)
            .eq(Favorite::getMovieId, movieId)
            .count() > 0;
    }

    /** 切换收藏状态 */
    @Transactional
    public boolean toggle(Long userId, Long movieId) {
        if (isFavorited(userId, movieId)) {
            // 已收藏 → 取消
            return lambdaUpdate()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getMovieId, movieId)
                .remove();
        } else {
            // 未收藏 → 添加
            Favorite fav = new Favorite();
            fav.setUserId(userId);
            fav.setMovieId(movieId);
            return save(fav);
        }
    }

    /** 获取用户收藏的电影 ID 列表 */
    public List<Long> getUserFavoriteMovieIds(Long userId) {
        return lambdaQuery()
            .eq(Favorite::getUserId, userId)
            .list()
            .stream()
            .map(Favorite::getMovieId)
            .toList();
    }

    /** 获取用户收藏的完整电影列表 */
    public List<Movie> getUserFavoriteMovies(Long userId) {
        List<Long> movieIds = getUserFavoriteMovieIds(userId);
        if (movieIds.isEmpty()) return List.of();
        return movieMapper.selectList(
            new LambdaQueryWrapper<Movie>()
                .in(Movie::getId, movieIds)
                .eq(Movie::getStatus, 1)
        );
    }
}
