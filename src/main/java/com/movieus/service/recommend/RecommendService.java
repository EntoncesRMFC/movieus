package com.movieus.service.recommend;

import com.movieus.entity.Movie;
import com.movieus.service.MovieService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecommendService {
    private static final int LIMIT = 12;
    private final CollaborativeFilter collaborative;
    private final ContentBasedFilter content;
    private final MovieService movies;

    public List<Movie> getRecommendations(Long userId) {
        Map<Long, Double> combined = new HashMap<>();
        if (userId != null) {
            var ratings = collaborative.buildRatingMatrix();
            if (ratings.getOrDefault(userId, Map.of()).size() >= 3) {
                merge(combined, collaborative.recommend(userId, ratings, 15, LIMIT), 0.6);
            }
            merge(combined, content.recommendByFavorites(userId, LIMIT), 0.4);
        }
        if (combined.isEmpty()) {
            return movies.available().stream().sorted(Comparator.comparingDouble(this::popularity).reversed())
                .limit(LIMIT).toList();
        }
        var ids = rankedIds(combined, LIMIT);
        var found = movies.listByIds(ids).stream().collect(Collectors.toMap(Movie::getId, movie -> movie));
        return ids.stream().map(found::get).filter(Objects::nonNull).toList();
    }

    private double popularity(Movie movie) {
        return 0.6 * Math.min(movie.getViewCount() / 10000.0, 1.0)
            + 0.4 * Objects.requireNonNullElse(movie.getAvgRating(), 0.0);
    }

    private static void merge(Map<Long, Double> totals, Map<Long, Double> scores, double weight) {
        double max = scores.values().stream().max(Double::compareTo).orElse(1.0);
        scores.forEach((id, score) -> totals.merge(id, weight * (score / max), Double::sum));
    }

    static List<Long> rankedIds(Map<Long, Double> scores, int limit) {
        return scores.entrySet().stream().sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(limit).map(Map.Entry::getKey).toList();
    }

    public List<Movie> getSimilarMovies(Long movieId) {
        var ids = content.recommendSimilarMovies(movieId, 6);
        return ids.isEmpty() ? List.of() : movies.listByIds(ids);
    }
}
