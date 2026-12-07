package com.movieus.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Movie;
import com.movieus.mapper.MovieMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieService extends ServiceImpl<MovieMapper, Movie> {
    public Page<Movie> search(String keyword, int pageNum, int pageSize) {
        return lambdaQuery().like(Movie::getTitle, keyword).or().like(Movie::getDirector, keyword)
            .or().like(Movie::getActors, keyword).eq(Movie::getStatus, 1)
            .orderByDesc(Movie::getCreateTime).page(new Page<>(pageNum, pageSize));
    }

    public List<Movie> available() {
        return lambdaQuery().eq(Movie::getStatus, 1).list();
    }

    public List<Movie> top(SFunction<Movie, ?> column, int limit) {
        return lambdaQuery().eq(Movie::getStatus, 1).orderByDesc(column).last("LIMIT " + limit).list();
    }

    @Transactional
    public void saveWithCategories(Movie movie, List<Long> categories) {
        saveOrUpdate(movie);
        if (categories == null || categories.isEmpty()) return;
        baseMapper.clearCategories(movie.getId());
        for (Long category : categories) baseMapper.addCategory(movie.getId(), category);
    }
}
