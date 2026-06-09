package com.movieus.controller;

import com.movieus.entity.User;
import com.movieus.service.FavoriteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 收藏控制器
 */
@Controller
@RequestMapping("/favorite")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /** 切换收藏 */
    @PostMapping("/toggle/{movieId}")
    public String toggle(@PathVariable Long movieId, HttpSession session,
                         RedirectAttributes ra) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/user/login";
        }
        boolean nowFavorited = favoriteService.toggle(user.getId(), movieId);
        ra.addFlashAttribute("msg", nowFavorited ? "已收藏" : "已取消收藏");
        return "redirect:/movie/" + movieId;
    }

    /** 我的收藏列表 */
    @GetMapping("/my")
    public String myFavorites(Model model, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/user/login";
        }
        model.addAttribute("favorites", favoriteService.getUserFavoriteMovies(user.getId()));
        return "user/favorites";
    }
}
