package com.movieus.service.recommend;

import com.movieus.entity.*;
import com.movieus.mapper.*;
import com.movieus.service.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContentBasedFilter {
    private final MovieService movies;
    private final MovieCategoryMapper categories;
    private final RatingMapper ratings;
    private final FavoriteMapper favorites;

    public Map<Long, Double> recommendByFavorites(Long userId, int limit) {
        var liked = new HashSet<>(favorites.movieIds(userId));
        liked.addAll(ratings.liked(userId));
        if (liked.isEmpty()) return Map.of();
        var catalog = movies.available();
        var examples = catalog.stream().filter(movie -> liked.contains(movie.getId())).toList();
        return similar(catalog, examples, limit);
    }

    public List<Long> recommendSimilarMovies(Long movieId, int limit) {
        Movie target = movies.getById(movieId);
        return target == null ? List.of() : List.copyOf(similar(movies.available(), List.of(target), limit).keySet());
    }

    private Map<Long, Double> similar(List<Movie> catalog, List<Movie> examples, int limit) {
        if (examples.isEmpty()) return Map.of();
        var tags = categories.selectList(null).stream().collect(Collectors.groupingBy(MovieCategory::getMovieId,
            Collectors.mapping(MovieCategory::getCategoryId, Collectors.toSet())));
        var seen = examples.stream().map(Movie::getId).collect(Collectors.toSet());
        Map<Long, Double> scores = new HashMap<>();
        for (Movie candidate : catalog) {
            if (seen.contains(candidate.getId())) continue;
            double score = 0;
            for (Movie example : examples) score += similarity(candidate, example, tags);
            if (score > 0) scores.put(candidate.getId(), score / examples.size());
        }
        Map<Long, Double> ranked = new LinkedHashMap<>();
        RecommendService.rankedIds(scores, limit).forEach(id -> ranked.put(id, scores.get(id)));
        return ranked;
    }

    // 分类使用 Jaccard 系数，导演和地区使用精确匹配。
    private double similarity(Movie a, Movie b, Map<Long, Set<Long>> tags) {
        var left = tags.getOrDefault(a.getId(), Set.of());
        var right = tags.getOrDefault(b.getId(), Set.of());
        long common = left.stream().filter(right::contains).count();
        long union = left.size() + right.size() - common;
        double score = union == 0 ? 0 : 0.5 * ((double) common / union);
        if (a.getDirector() != null && a.getDirector().equals(b.getDirector())) score += 0.3;
        if (a.getRegion() != null && a.getRegion().equals(b.getRegion())) score += 0.2;
        return score;
    }
}
