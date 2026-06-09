package com.movieus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Movie;
import com.movieus.entity.MovieCategory;
import com.movieus.mapper.MovieCategoryMapper;
import com.movieus.mapper.MovieMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService extends ServiceImpl<MovieMapper, Movie> {

    private final MovieCategoryMapper movieCategoryMapper;

    public MovieService(MovieCategoryMapper movieCategoryMapper) {
        this.movieCategoryMapper = movieCategoryMapper;
    }

    /** 根据分类查电影 */
    public List<Movie> findByCategory(Long categoryId) {
        return baseMapper.selectList(
            new LambdaQueryWrapper<Movie>()
                .inSql(Movie::getId,
                    "SELECT movie_id FROM movie_category WHERE category_id = " + categoryId)
                .eq(Movie::getStatus, 1)
                .orderByDesc(Movie::getCreateTime)
        );
    }

    /** 搜索电影 */
    public Page<Movie> search(String keyword, int pageNum, int pageSize) {
        Page<Movie> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectPage(page,
            new LambdaQueryWrapper<Movie>()
                .like(Movie::getTitle, keyword)
                .or().like(Movie::getDirector, keyword)
                .or().like(Movie::getActors, keyword)
                .eq(Movie::getStatus, 1)
                .orderByDesc(Movie::getCreateTime)
        );
    }

    /** 热门电影 Top-N */
    public List<Movie> getHotMovies(int limit) {
        return lambdaQuery()
            .eq(Movie::getStatus, 1)
            .orderByDesc(Movie::getViewCount)
            .last("LIMIT " + limit)
            .list();
    }

    /** 最新上线 */
    public List<Movie> getLatestMovies(int limit) {
        return lambdaQuery()
            .eq(Movie::getStatus, 1)
            .orderByDesc(Movie::getCreateTime)
            .last("LIMIT " + limit)
            .list();
    }

    /** 高分电影 */
    public List<Movie> getTopRatedMovies(int limit) {
        return lambdaQuery()
            .eq(Movie::getStatus, 1)
            .orderByDesc(Movie::getAvgRating)
            .last("LIMIT " + limit)
            .list();
    }

    /** 更新电影分类关联 */
    @org.springframework.transaction.annotation.Transactional
    public void updateMovieCategories(Long movieId, List<Long> categoryIds) {
        // 删除旧关联
        movieCategoryMapper.delete(
            new LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getMovieId, movieId)
        );
        // 添加新关联
        for (Long categoryId : categoryIds) {
            MovieCategory mc = new MovieCategory();
            mc.setMovieId(movieId);
            mc.setCategoryId(categoryId);
            movieCategoryMapper.insert(mc);
        }
    }

    /** 获取电影的当前分类ID列表 */
    public List<Long> getMovieCategoryIds(Long movieId) {
        return movieCategoryMapper.selectList(
            new LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getMovieId, movieId)
        ).stream().map(MovieCategory::getCategoryId).toList();
    }
}
