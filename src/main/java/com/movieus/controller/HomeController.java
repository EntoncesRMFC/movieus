package com.movieus.controller;

import com.movieus.entity.Movie;
import com.movieus.entity.Category;
import com.movieus.entity.User;
import com.movieus.service.MovieService;
import com.movieus.service.CategoryService;
import com.movieus.service.recommend.RecommendService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 首页控制器：展示推荐、热门、最新、分类导航
 */
@Controller
public class HomeController {

    private final MovieService movieService;
    private final CategoryService categoryService;
    private final RecommendService recommendService;

    public HomeController(MovieService movieService,
                          CategoryService categoryService,
                          RecommendService recommendService) {
        this.movieService = movieService;
        this.categoryService = categoryService;
        this.recommendService = recommendService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model, HttpSession session) {
        // 个性化推荐（登录用户专属）
        User currentUser = (User) session.getAttribute("currentUser");
        List<Movie> recommendations;
        if (currentUser != null) {
            recommendations = recommendService.getRecommendations(currentUser.getId());
        } else {
            // 游客 → 热门+高分
            recommendations = recommendService.getRecommendations(null);
        }

        List<Movie> hotMovies = movieService.getHotMovies(8);
        List<Movie> latestMovies = movieService.getLatestMovies(8);
        List<Movie> topRatedMovies = movieService.getTopRatedMovies(8);
        List<Category> categories = categoryService.list();

        model.addAttribute("recommendations", recommendations);
        model.addAttribute("hotMovies", hotMovies);
        model.addAttribute("latestMovies", latestMovies);
        model.addAttribute("topRatedMovies", topRatedMovies);
        model.addAttribute("categories", categories);
        return "index";
    }
}
