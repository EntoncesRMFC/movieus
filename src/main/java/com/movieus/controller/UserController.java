package com.movieus.controller;

import com.movieus.entity.User;
import com.movieus.service.CategoryService;
import com.movieus.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户控制器：注册、登录、个人信息
 */
@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final CategoryService categoryService;

    public UserController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "user/register";
    }

    @PostMapping("/register")
    public String doRegister(User user, RedirectAttributes ra) {
        if (userService.register(user)) {
            ra.addFlashAttribute("msg", "注册成功，请登录");
            return "redirect:/user/login";
        } else {
            ra.addFlashAttribute("error", "用户名已存在");
            return "redirect:/user/register";
        }
    }

    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        // 从 session 获取当前登录用户
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/user/login";
        }
        model.addAttribute("user", currentUser);
        model.addAttribute("categories", categoryService.list());
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(User user, HttpSession session, RedirectAttributes ra) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/user/login";
        }
        user.setId(currentUser.getId());
        user.setPassword(null);  // 不更新密码
        userService.updateById(user);
        session.setAttribute("currentUser", userService.getById(currentUser.getId()));
        ra.addFlashAttribute("msg", "个人信息已更新");
        return "redirect:/user/profile";
    }
}
