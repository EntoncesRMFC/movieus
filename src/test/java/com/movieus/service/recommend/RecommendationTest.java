package com.movieus.service.recommend;

import com.movieus.entity.Movie;
import com.movieus.mapper.RatingMapper;
import com.movieus.service.MovieService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecommendationTest {
    @Test
    void predictsOnlyUnratedMoviesUsingNeighborDeviationFromMean() {
        var filter = new CollaborativeFilter(mock(RatingMapper.class));
        var matrix = Map.of(1L, Map.of(10L, 4.0, 11L, 2.0), 2L, Map.of(10L, 4.0, 11L, 2.0, 12L, 5.0));
        var predictions = filter.recommend(1L, matrix, 15, 12);
        assertEquals(List.of(12L), List.copyOf(predictions.keySet()));
        assertEquals(3.0 + 5.0 - 11.0 / 3.0, predictions.get(12L), 1e-10);
        assertTrue(filter.recommend(3L, matrix, 15, 12).isEmpty());
    }

    @Test
    void keepsBlendedOrderWhenDatabaseReturnsDifferentOrder() {
        var collaborative = mock(CollaborativeFilter.class);
        var content = mock(ContentBasedFilter.class);
        var movies = mock(MovieService.class);
        var service = new RecommendService(collaborative, content, movies);
        var ratings = Map.of(1L, Map.of(10L, 5.0, 11L, 4.0, 12L, 3.0));
        var first = movie(20L);
        var second = movie(30L);
        when(collaborative.buildRatingMatrix()).thenReturn(ratings);
        when(collaborative.recommend(1L, ratings, 15, 12)).thenReturn(Map.of(20L, 5.0, 30L, 4.0));
        when(content.recommendByFavorites(1L, 12)).thenReturn(Map.of(30L, 0.8));
        when(movies.listByIds(List.of(30L, 20L))).thenReturn(List.of(first, second));
        assertEquals(List.of(second, first), service.getRecommendations(1L));
    }

    private static Movie movie(long id) {
        Movie movie = new Movie();
        movie.setId(id);
        return movie;
    }
}
