package com.movieus.service.recommend;

import com.movieus.entity.*;
import com.movieus.mapper.FavoriteMapper;
import com.movieus.mapper.MovieCategoryMapper;
import com.movieus.mapper.MovieMapper;
import com.movieus.mapper.RatingMapper;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 基于内容的推荐算法
 *
 * 核心思想：分析电影自身的特征（分类、导演、演员等），
 * 如果用户喜欢某部电影，就推荐特征相似的电影给用户。
 *
 * 特征向量组成：
 * - 分类标签（one-hot）
 * - 导演（字符串相似度）
 * - 地区（相同加分）
 *
 * 适用于：用户没有评分/行为数据时的冷启动场景
 */
@Component
public class ContentBasedFilter {

    private final MovieMapper movieMapper;
    private final MovieCategoryMapper movieCategoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final RatingMapper ratingMapper;

    public ContentBasedFilter(MovieMapper movieMapper,
                              MovieCategoryMapper movieCategoryMapper,
                              FavoriteMapper favoriteMapper,
                              RatingMapper ratingMapper) {
        this.movieMapper = movieMapper;
        this.movieCategoryMapper = movieCategoryMapper;
        this.favoriteMapper = favoriteMapper;
        this.ratingMapper = ratingMapper;
    }

    /**
     * 获取某部电影的分类ID列表
     */
    private Set<Long> getCategoryIds(Long movieId) {
        return movieCategoryMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getMovieId, movieId)
        ).stream().map(MovieCategory::getCategoryId).collect(Collectors.toSet());
    }

    /**
     * 计算两部电影的内容相似度（0~1）
     *
     * 加权计算：
     * - 分类重叠度（权重 0.5）
     * - 导演相同（权重 0.3）
     * - 地区相同（权重 0.2）
     */
    public double movieSimilarity(Movie movieA, Movie movieB) {
        if (movieA.getId().equals(movieB.getId())) return 0.0;

        double score = 0.0;

        // 1. 分类相似度（Jaccard 相似系数）
        Set<Long> catsA = getCategoryIds(movieA.getId());
        Set<Long> catsB = getCategoryIds(movieB.getId());
        if (!catsA.isEmpty() && !catsB.isEmpty()) {
            Set<Long> intersection = new HashSet<>(catsA);
            intersection.retainAll(catsB);
            Set<Long> union = new HashSet<>(catsA);
            union.addAll(catsB);
            double jaccard = (double) intersection.size() / union.size();
            score += 0.5 * jaccard;
        }

        // 2. 导演相同
        if (movieA.getDirector() != null && movieA.getDirector().equals(movieB.getDirector())) {
            score += 0.3;
        }

        // 3. 地区相同
        if (movieA.getRegion() != null && movieA.getRegion().equals(movieB.getRegion())) {
            score += 0.2;
        }

        return score;
    }

    /**
     * 基于用户喜欢的电影，推荐相似电影
     */
    public Map<Long, Double> recommendByFavorites(Long userId, int n) {
        // 获取用户收藏或高评分（>=4分）的电影
        Set<Long> likedMovieIds = new HashSet<>();

        // 从收藏中获取
        List<Favorite> favorites = favoriteMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
        );
        favorites.forEach(f -> likedMovieIds.add(f.getMovieId()));

        // 从高评分中获取
        List<Rating> highRatings = ratingMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .ge(Rating::getScore, 4.0)
        );
        highRatings.forEach(r -> likedMovieIds.add(r.getMovieId()));

        if (likedMovieIds.isEmpty()) return Collections.emptyMap();

        // 获取所有上架电影
        List<Movie> allMovies = movieMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Movie>()
                .eq(Movie::getStatus, 1)
        );

        // 喜欢电影的详细信息
        List<Movie> likedMovies = allMovies.stream()
            .filter(m -> likedMovieIds.contains(m.getId()))
            .toList();

        Map<Long, Double> scores = new HashMap<>();

        for (Movie movie : allMovies) {
            if (likedMovieIds.contains(movie.getId())) continue;

            // 计算与所有喜欢电影的平均相似度
            double avgSim = 0;
            for (Movie liked : likedMovies) {
                avgSim += movieSimilarity(movie, liked);
            }
            avgSim /= likedMovies.size();

            if (avgSim > 0) {
                scores.put(movie.getId(), avgSim);
            }
        }

        return scores.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(n)
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));
    }

    /**
     * 基于一部电影，推荐相似的电影（用于电影详情页）
     */
    public List<Long> recommendSimilarMovies(Long movieId, int n) {
        Movie target = movieMapper.selectById(movieId);
        if (target == null) return Collections.emptyList();

        List<Movie> allMovies = movieMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Movie>()
                .eq(Movie::getStatus, 1)
        );

        Map<Long, Double> scores = new HashMap<>();
        for (Movie movie : allMovies) {
            double sim = movieSimilarity(target, movie);
            if (sim > 0) {
                scores.put(movie.getId(), sim);
            }
        }

        return scores.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(n)
            .map(Map.Entry::getKey)
            .toList();
    }
}
