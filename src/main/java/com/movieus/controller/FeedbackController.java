package com.movieus.controller;

import com.movieus.entity.Comment;
import com.movieus.entity.User;
import com.movieus.mapper.CommentMapper;
import com.movieus.mapper.FavoriteMapper;
import com.movieus.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService feedback;
    private final FavoriteMapper favorites;
    private final CommentMapper comments;

    @PostMapping("/movie/{id}/rate")
    public String rate(@PathVariable long id, @RequestParam double score,
                       @SessionAttribute(value="currentUser", required=false) User user, RedirectAttributes flash) {
        if (user == null) return "redirect:/user/login";
        feedback.rate(user.getId(), id, score);
        flash.addFlashAttribute("msg", "评分成功：" + score + " 分");
        return "redirect:/movie/" + id;
    }

    @PostMapping("/favorite/toggle/{movieId}")
    public String toggle(@PathVariable long movieId, @SessionAttribute("currentUser") User user, RedirectAttributes flash) {
        boolean saved = feedback.toggle(user.getId(), movieId);
        flash.addFlashAttribute("msg", saved ? "已收藏" : "已取消收藏");
        return "redirect:/movie/" + movieId;
    }

    @GetMapping("/favorite/my")
    public String favorites(@SessionAttribute("currentUser") User user, Model model) {
        model.addAttribute("favorites", favorites.movies(user.getId()));
        return "user/favorites";
    }

    @PostMapping("/comment/add")
    public String comment(@RequestParam long movieId, @RequestParam String content,
                          @SessionAttribute("currentUser") User user, RedirectAttributes flash) {
        Comment comment = new Comment();
        comment.setUserId(user.getId());
        comment.setMovieId(movieId);
        comment.setContent(content);
        comments.insert(comment);
        flash.addFlashAttribute("msg", "评论发表成功");
        return "redirect:/movie/" + movieId;
    }
}
