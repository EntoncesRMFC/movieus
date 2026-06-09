package com.movieus.controller;

import com.movieus.entity.Comment;
import com.movieus.entity.User;
import com.movieus.service.CommentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 评论控制器
 */
@Controller
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /** 发表评论 */
    @PostMapping("/add")
    public String add(@RequestParam Long movieId, @RequestParam String content,
                      HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/user/login";
        }
        Comment comment = new Comment();
        comment.setUserId(user.getId());
        comment.setMovieId(movieId);
        comment.setContent(content);
        commentService.save(comment);
        ra.addFlashAttribute("msg", "评论发表成功");
        return "redirect:/movie/" + movieId;
    }
}
