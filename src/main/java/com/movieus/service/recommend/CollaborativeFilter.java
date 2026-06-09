package com.movieus.service.recommend;

import com.movieus.entity.Rating;
import com.movieus.mapper.RatingMapper;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * User-Based 协同过滤推荐算法
 *
 * 核心思想：找到与目标用户口味相似的其他用户，用他们的评分来预测目标用户对未看过的电影的喜好。
 *
 * 算法步骤：
 * 1. 构建用户-电影评分矩阵
 * 2. 计算目标用户与其他用户的余弦相似度
 * 3. 选取 Top-K 个最相似用户（邻居）
 * 4. 用邻居的加权评分预测目标用户的缺失评分
 * 5. 返回预测评分最高的 Top-N 电影
 */
@Component
public class CollaborativeFilter {

    private final RatingMapper ratingMapper;

    public CollaborativeFilter(RatingMapper ratingMapper) {
        this.ratingMapper = ratingMapper;
    }

    /**
     * 获取所有评分数据并构建用户-电影评分矩阵
     */
    public Map<Long, Map<Long, Double>> buildRatingMatrix() {
        List<Rating> allRatings = ratingMapper.selectList(null);
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();

        for (Rating r : allRatings) {
            matrix
                .computeIfAbsent(r.getUserId(), k -> new HashMap<>())
                .put(r.getMovieId(), r.getScore());
        }
        return matrix;
    }

    /**
     * 计算两个用户之间的余弦相似度
     *
     * cos(u, v) = Σ(rui * rvi) / (√Σ(rui²) * √Σ(rvi²))
     * 其中 i 是两个用户共同评分过的电影
     */
    public double cosineSimilarity(Map<Long, Double> user1Ratings,
                                   Map<Long, Double> user2Ratings) {
        // 找出共同评分的电影
        Set<Long> commonMovies = new HashSet<>(user1Ratings.keySet());
        commonMovies.retainAll(user2Ratings.keySet());

        if (commonMovies.isEmpty()) return 0.0;

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (Long movieId : commonMovies) {
            double r1 = user1Ratings.get(movieId);
            double r2 = user2Ratings.get(movieId);
            dotProduct += r1 * r2;
            norm1 += r1 * r1;
            norm2 += r2 * r2;
        }

        if (norm1 == 0.0 || norm2 == 0.0) return 0.0;
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 为目标用户生成推荐（基于协作用户的加权预测评分）
     *
     * @param targetUserId 目标用户ID
     * @param ratingMatrix 评分矩阵
     * @param k            选取的邻居数量
     * @param n            返回的推荐数量
     * @return Map<电影ID, 预测评分>，按评分降序
     */
    public Map<Long, Double> recommend(Long targetUserId,
                                       Map<Long, Map<Long, Double>> ratingMatrix,
                                       int k, int n) {
        Map<Long, Double> targetRatings = ratingMatrix.get(targetUserId);
        if (targetRatings == null || targetRatings.isEmpty()) {
            return Collections.emptyMap();  // 新用户，冷启动交给上层
        }

        // 1. 计算目标用户与所有其他用户的相似度
        Map<Long, Double> similarities = new HashMap<>();
        double targetAvg = targetRatings.values().stream()
            .mapToDouble(Double::doubleValue).average().orElse(0);

        for (Map.Entry<Long, Map<Long, Double>> entry : ratingMatrix.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(targetUserId)) continue;

            double sim = cosineSimilarity(targetRatings, entry.getValue());
            if (sim > 0) {
                similarities.put(otherUserId, sim);
            }
        }

        // 2. 选取 Top-K 个最相似邻居
        List<Long> neighbors = similarities.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(k)
            .map(Map.Entry::getKey)
            .toList();

        if (neighbors.isEmpty()) return Collections.emptyMap();

        // 3. 预测目标用户对未评分电影的评分
        Set<Long> ratedByTarget = targetRatings.keySet();
        Map<Long, Double> predictions = new HashMap<>();
        Map<Long, Double> simSums = new HashMap<>();

        for (Long neighborId : neighbors) {
            Map<Long, Double> neighborRatings = ratingMatrix.get(neighborId);
            double neighborAvg = neighborRatings.values().stream()
                .mapToDouble(Double::doubleValue).average().orElse(0);
            double sim = similarities.get(neighborId);

            for (Map.Entry<Long, Double> movieRating : neighborRatings.entrySet()) {
                Long movieId = movieRating.getKey();
                if (ratedByTarget.contains(movieId)) continue;  // 跳过已评分的

                double adjustedScore = sim * (movieRating.getValue() - neighborAvg);
                predictions.merge(movieId, adjustedScore, Double::sum);
                simSums.merge(movieId, sim, Double::sum);
            }
        }

        // 4. 归一化预测评分并返回 Top-N
        for (Long movieId : predictions.keySet()) {
            double sum = simSums.get(movieId);
            if (sum > 0) {
                predictions.put(movieId, targetAvg + predictions.get(movieId) / sum);
            }
        }

        return predictions.entrySet().stream()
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
     * 便捷方法：完整流程
     */
    public List<Long> getRecommendations(Long userId, int k, int n) {
        Map<Long, Map<Long, Double>> matrix = buildRatingMatrix();
        Map<Long, Double> result = recommend(userId, matrix, k, n);
        return new ArrayList<>(result.keySet());
    }
}
