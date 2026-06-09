package com.movieus.service.recommend;

import com.movieus.entity.Movie;
import com.movieus.mapper.MovieMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 混合推荐引擎
 *
 * 融合策略：
 * ┌─────────────────────────────────────────┐
 * │  CF推荐结果 (权重 α=0.6)                  │
 * │  + CB推荐结果 (权重 β=0.4)                │
 * │  → 加权融合排序                           │
 * │                                          │
 * │  冷启动处理:                              │
 * │  - 新用户（无评分记录）→ 热门 + 高分      │
 * │  - 有评分但无邻居 → 仅基于内容            │
 * │  - 正常用户 → 混合推荐                    │
 * └─────────────────────────────────────────┘
 */
@Service
public class RecommendService {

    private final CollaborativeFilter collaborativeFilter;
    private final ContentBasedFilter contentBasedFilter;
    private final MovieMapper movieMapper;

    private static final double CF_WEIGHT = 0.6;   // 协同过滤权重
    private static final double CB_WEIGHT = 0.4;   // 基于内容权重
    private static final int NEIGHBORS = 15;        // 邻居数量
    private static final int TOP_N = 12;            // 推荐数量

    public RecommendService(CollaborativeFilter collaborativeFilter,
                            ContentBasedFilter contentBasedFilter,
                            MovieMapper movieMapper) {
        this.collaborativeFilter = collaborativeFilter;
        this.contentBasedFilter = contentBasedFilter;
        this.movieMapper = movieMapper;
    }

    /**
     * 混合推荐：协同过滤 + 基于内容 + 冷启动兜底
     *
     * @param userId 用户ID（游客传null）
     * @return 推荐电影列表
     */
    public List<Movie> getRecommendations(Long userId) {
        Map<Long, Double> cfResult = null;
        Map<Long, Double> cbResult = null;
        boolean isColdStart = true;

        if (userId != null) {
            // 1. 尝试协同过滤
            Map<Long, Map<Long, Double>> matrix = collaborativeFilter.buildRatingMatrix();
            Map<Long, Double> targetRatings = matrix.get(userId);

            if (targetRatings != null && targetRatings.size() >= 3) {
                cfResult = collaborativeFilter.recommend(userId, matrix, NEIGHBORS, TOP_N);
                if (cfResult != null && !cfResult.isEmpty()) {
                    isColdStart = false;
                }
            }

            // 2. 基于内容推荐
            cbResult = contentBasedFilter.recommendByFavorites(userId, TOP_N);
            if (cbResult != null && !cbResult.isEmpty()) {
                isColdStart = false;
            }
        }

        // 3. 冷启动 → 热门 + 高分电影
        if (isColdStart) {
            return getHotAndTopRated();
        }

        // 4. 加权融合
        return mergeResults(cfResult, cbResult);
    }

    /**
     * 加权融合两个推荐结果
     *
     * finalScore(movie) = α × normalize(CF_score) + β × normalize(CB_score)
     */
    private List<Movie> mergeResults(Map<Long, Double> cfResult,
                                     Map<Long, Double> cbResult) {
        Map<Long, Double> finalScores = new HashMap<>();

        // 归一化 CF 结果
        double cfMax = cfResult != null ? cfResult.values().stream()
            .max(Double::compareTo).orElse(1.0) : 1.0;
        if (cfResult != null) {
            for (Map.Entry<Long, Double> e : cfResult.entrySet()) {
                finalScores.merge(e.getKey(), CF_WEIGHT * (e.getValue() / cfMax), Double::sum);
            }
        }

        // 归一化 CB 结果
        double cbMax = cbResult != null ? cbResult.values().stream()
            .max(Double::compareTo).orElse(1.0) : 1.0;
        if (cbResult != null) {
            for (Map.Entry<Long, Double> e : cbResult.entrySet()) {
                finalScores.merge(e.getKey(), CB_WEIGHT * (e.getValue() / cbMax), Double::sum);
            }
        }

        // 排序并转换为 Movie 列表
        List<Long> sortedIds = finalScores.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(TOP_N)
            .map(Map.Entry::getKey)
            .toList();

        if (sortedIds.isEmpty()) {
            return getHotAndTopRated();  // 兜底
        }

        List<Movie> movies = movieMapper.selectBatchIds(sortedIds);
        // 按推荐分数排序（而不是按ID排序）
        Map<Long, Movie> movieMap = movies.stream()
            .collect(Collectors.toMap(Movie::getId, m -> m));
        return sortedIds.stream()
            .map(movieMap::get)
            .filter(Objects::nonNull)
            .toList();
    }

    /**
     * 冷启动策略：热门 + 高分 混合
     */
    private List<Movie> getHotAndTopRated() {
        List<Movie> allMovies = movieMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Movie>()
                .eq(Movie::getStatus, 1)
        );

        // 综合排序：60%播放量 + 40%评分
        return allMovies.stream()
            .sorted((a, b) -> {
                double scoreA = 0.6 * normalize(a.getViewCount(), 10000)
                              + 0.4 * (a.getAvgRating() != null ? a.getAvgRating() : 0);
                double scoreB = 0.6 * normalize(b.getViewCount(), 10000)
                              + 0.4 * (b.getAvgRating() != null ? b.getAvgRating() : 0);
                return Double.compare(scoreB, scoreA);
            })
            .limit(TOP_N)
            .toList();
    }

    private double normalize(double value, double max) {
        return Math.min(value / max, 1.0);
    }

    /**
     * 电影详情页的相似推荐
     */
    public List<Movie> getSimilarMovies(Long movieId) {
        List<Long> ids = contentBasedFilter.recommendSimilarMovies(movieId, 6);
        if (ids.isEmpty()) return Collections.emptyList();
        return movieMapper.selectBatchIds(ids);
    }
}
