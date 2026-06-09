package com.movieus.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieus.entity.Movie;
import com.movieus.entity.Comment;
import com.movieus.entity.User;
import com.movieus.service.*;
import com.movieus.service.recommend.RecommendService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 电影控制器：详情、搜索、播放、分类浏览、评分
 */
@Controller
@RequestMapping("/movie")
public class MovieController {

    private final MovieService movieService;
    private final CommentService commentService;
    private final FavoriteService favoriteService;
    private final RatingService ratingService;
    private final SoundtrackService soundtrackService;
    private final CategoryService categoryService;
    private final RecommendService recommendService;

    public MovieController(MovieService movieService, CommentService commentService,
                           FavoriteService favoriteService, RatingService ratingService,
                           SoundtrackService soundtrackService, CategoryService categoryService,
                           RecommendService recommendService) {
        this.movieService = movieService;
        this.commentService = commentService;
        this.favoriteService = favoriteService;
        this.ratingService = ratingService;
        this.soundtrackService = soundtrackService;
        this.categoryService = categoryService;
        this.recommendService = recommendService;
    }

    /** 电影详情 + 播放页 */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        Movie movie = movieService.getById(id);
        if (movie == null || movie.getStatus() == 0) {
            return "error/404";
        }

        // 播放量 +1
        movie.setViewCount(movie.getViewCount() + 1);
        movieService.updateById(movie);

        // 评论列表
        Page<Comment> commentPage = commentService.getCommentsByMovie(id, 1, 10);

        // 是否已收藏 + 当前用户评分
        User currentUser = (User) session.getAttribute("currentUser");
        boolean favorited = false;
        Double myRating = null;
        if (currentUser != null) {
            favorited = favoriteService.isFavorited(currentUser.getId(), id);
            myRating = ratingService.getUserRating(currentUser.getId(), id);
        }

        // 相似电影推荐（基于内容）
        List<Movie> similarMovies = recommendService.getSimilarMovies(id);

        model.addAttribute("movie", movie);
        model.addAttribute("comments", commentPage.getRecords());
        model.addAttribute("favorited", favorited);
        model.addAttribute("myRating", myRating);
        model.addAttribute("soundtracks", soundtrackService.getByMovie(id));
        model.addAttribute("similarMovies", similarMovies);
        model.addAttribute("categories", categoryService.list());
        return "movie/detail";
    }

    /** 提交评分 */
    @PostMapping("/{id}/rate")
    public String rate(@PathVariable Long id, @RequestParam Double score,
                       HttpSession session, RedirectAttributes ra) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/user/login";
        }
        ratingService.rate(currentUser.getId(), id, score);
        ra.addFlashAttribute("msg", "评分成功：" + score + " 分");
        return "redirect:/movie/" + id;
    }

    /** 分类浏览 */
    @GetMapping("/category/{categoryId}")
    public String byCategory(@PathVariable Long categoryId, Model model) {
        List<Movie> movies = movieService.findByCategory(categoryId);
        model.addAttribute("movies", movies);
        model.addAttribute("currentCategory", categoryService.getById(categoryId));
        model.addAttribute("categories", categoryService.list());
        return "movie/category";
    }

    /** 搜索 */
    @GetMapping("/search")
    public String search(@RequestParam String keyword,
                         @RequestParam(defaultValue = "1") int page,
                         Model model) {
        Page<Movie> moviePage = movieService.search(keyword, page, 12);
        model.addAttribute("movies", moviePage.getRecords());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", (int) moviePage.getCurrent());
        model.addAttribute("totalPages", (int) moviePage.getPages());
        model.addAttribute("categories", categoryService.list());
        return "movie/search";
    }
}
