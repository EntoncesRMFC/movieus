package com.movieus.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieus.entity.Category;
import com.movieus.entity.Movie;
import com.movieus.entity.User;
import com.movieus.mapper.*;
import com.movieus.service.*;
import com.movieus.service.recommend.RecommendService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class MovieController {
    private final MovieService movieService;
    private final CommentMapper comments;
    private final FavoriteMapper favorites;
    private final RatingMapper ratings;
    private final SoundtrackMapper tracks;
    private final CategoryMapper categories;
    private final RecommendService recommendService;

    @ModelAttribute("categories")
    public List<Category> categories() {
        return categories.selectList(null);
    }

    @GetMapping({"/", "/index"})
    public String index(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        model.addAttribute("recommendations", recommendService.getRecommendations(currentUser == null ? null : currentUser.getId()));
        model.addAttribute("hotMovies", movieService.top(Movie::getViewCount, 8));
        model.addAttribute("latestMovies", movieService.top(Movie::getCreateTime, 8));
        model.addAttribute("topRatedMovies", movieService.top(Movie::getAvgRating, 8));
        return "index";
    }

    @GetMapping("/soundtrack")
    public String list(Model model) {
        model.addAttribute("soundtracks", tracks.selectList(null));
        return "soundtrack/list";
    }

    @GetMapping("/movie/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        movieService.getBaseMapper().countView(id);
        Movie movie = movieService.getById(id);
        if (movie == null || movie.getStatus() == 0) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        }

        User user = (User) session.getAttribute("currentUser");
        model.addAttribute("movie", movie);
        model.addAttribute("comments", comments.latestForMovie(id));
        model.addAttribute("favorited", user != null && favorites.contains(user.getId(), id));
        model.addAttribute("myRating", user == null ? null : ratings.score(user.getId(), id));
        model.addAttribute("soundtracks", tracks.forMovie(id));
        model.addAttribute("similarMovies", recommendService.getSimilarMovies(id));
        return "movie/detail";
    }

    @GetMapping("/movie/category/{categoryId}")
    public String byCategory(@PathVariable Long categoryId, Model model) {
        model.addAttribute("movies", movieService.getBaseMapper().byCategory(categoryId));
        model.addAttribute("currentCategory", categories.selectById(categoryId));
        return "movie/category";
    }

    @GetMapping("/movie/search")
    public String search(@RequestParam String keyword,
                         @RequestParam(defaultValue = "1") int page,
                         Model model) {
        Page<Movie> moviePage = movieService.search(keyword, page, 12);
        model.addAttribute("movies", moviePage.getRecords());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", (int) moviePage.getCurrent());
        model.addAttribute("totalPages", (int) moviePage.getPages());
        return "movie/search";
    }
}
