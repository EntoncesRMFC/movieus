package com.movieus.service.recommend;

import com.movieus.entity.Rating;
import com.movieus.mapper.RatingMapper;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CollaborativeFilter {
    private final RatingMapper ratings;

    public Map<Long, Map<Long, Double>> buildRatingMatrix() {
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();
        for (Rating rating : ratings.selectList(null)) {
            matrix.computeIfAbsent(rating.getUserId(), id -> new HashMap<>()).put(rating.getMovieId(), rating.getScore());
        }
        return matrix;
    }

    // 两个向量只取双方都评过分的影片。
    public double cosineSimilarity(Map<Long, Double> left, Map<Long, Double> right) {
        var common = new HashSet<>(left.keySet());
        common.retainAll(right.keySet());
        double dot = 0, normLeft = 0, normRight = 0;
        for (Long id : common) {
            double a = left.get(id), b = right.get(id);
            dot += a * b;
            normLeft += a * a;
            normRight += b * b;
        }
        return normLeft == 0 || normRight == 0 ? 0 : dot / (Math.sqrt(normLeft) * Math.sqrt(normRight));
    }

    public Map<Long, Double> recommend(Long userId, Map<Long, Map<Long, Double>> matrix, int neighbors, int limit) {
        var target = matrix.get(userId);
        if (target == null || target.isEmpty()) return Map.of();
        Map<Long, Double> similarities = new HashMap<>();
        matrix.forEach((id, profile) -> {
            if (id.equals(userId)) return;
            double score = cosineSimilarity(target, profile);
            if (score > 0) similarities.put(id, score);
        });
        Map<Long, Double> predictions = new HashMap<>(), weights = new HashMap<>();
        for (Long id : RecommendService.rankedIds(similarities, neighbors)) {
            var profile = matrix.get(id);
            double mean = average(profile), weight = similarities.get(id);
            profile.forEach((movie, rating) -> {
                if (target.containsKey(movie)) return;
                predictions.merge(movie, weight * (rating - mean), Double::sum);
                weights.merge(movie, weight, Double::sum);
            });
        }
        double mean = average(target);
        predictions.replaceAll((movie, sum) -> mean + sum / weights.get(movie));
        Map<Long, Double> ranked = new LinkedHashMap<>();
        RecommendService.rankedIds(predictions, limit).forEach(id -> ranked.put(id, predictions.get(id)));
        return ranked;
    }

    private static double average(Map<Long, Double> profile) {
        return profile.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
}
