package com.movieus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieus.entity.*;
import com.movieus.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 管理员后台控制器
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final MovieService movieService;
    private final CommentService commentService;
    private final CategoryService categoryService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(AdminService adminService, UserService userService,
                           MovieService movieService, CommentService commentService,
                           CategoryService categoryService, PasswordEncoder passwordEncoder) {
        this.adminService = adminService;
        this.userService = userService;
        this.movieService = movieService;
        this.commentService = commentService;
        this.categoryService = categoryService;
        this.passwordEncoder = passwordEncoder;
    }

    /* ==================== 登录 ==================== */

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String doLogin(String username, String password,
                          HttpSession session, RedirectAttributes ra) {
        if (adminService.login(username, password)) {
            Admin admin = adminService.findByUsername(username);
            session.setAttribute("adminUser", admin);
            return "redirect:/admin/dashboard";
        }
        ra.addFlashAttribute("error", "用户名或密码错误");
        return "redirect:/admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("adminUser");
        return "redirect:/admin/login";
    }

    /* ==================== 仪表盘 ==================== */

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("movieCount", movieService.count());
        model.addAttribute("commentCount", commentService.count());
        return "admin/dashboard";
    }

    /* ==================== 用户管理 ==================== */

    @GetMapping("/users")
    public String userList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(required = false) String keyword,
                           Model model) {
        Page<User> userPage = new Page<>(page, 10);
        if (keyword != null && !keyword.isEmpty()) {
            userPage = userService.page(userPage,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword));
        } else {
            userPage = userService.page(userPage);
        }
        model.addAttribute("users", userPage.getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/user-list";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.removeById(id);
        ra.addFlashAttribute("msg", "用户已删除");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserPage(@PathVariable Long id, Model model) {
        User user = userService.getById(id);
        model.addAttribute("editUser", user);
        return "admin/user-edit";
    }

    @PostMapping("/users/update")
    public String updateUser(User user, RedirectAttributes ra) {
        User existing = userService.getById(user.getId());
        existing.setNickname(user.getNickname());
        existing.setEmail(user.getEmail());
        existing.setGender(user.getGender());
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userService.updateById(existing);
        ra.addFlashAttribute("msg", "用户信息已更新");
        return "redirect:/admin/users";
    }

    /* ==================== 评论管理 ==================== */

    @GetMapping("/comments")
    public String commentList(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(required = false) String keyword,
                              Model model) {
        Page<Comment> commentPage = new Page<>(page, 10);
        if (keyword != null && !keyword.isBlank()) {
            commentPage = commentService.page(commentPage,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Comment>()
                    .like(Comment::getContent, keyword)
                    .orderByDesc(Comment::getCreateTime));
        } else {
            commentPage = commentService.page(commentPage,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Comment>()
                    .orderByDesc(Comment::getCreateTime));
        }
        model.addAttribute("comments", commentPage.getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/comment-list";
    }

    @PostMapping("/comments/delete/{id}")
    public String deleteComment(@PathVariable Long id, RedirectAttributes ra) {
        commentService.removeById(id);
        ra.addFlashAttribute("msg", "评论已删除");
        return "redirect:/admin/comments";
    }

    /* ==================== 电影管理 ==================== */

    @GetMapping("/movies")
    public String movieList(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(required = false) String keyword,
                            Model model) {
        Page<Movie> moviePage = new Page<>(page, 10);
        if (keyword != null && !keyword.isEmpty()) {
            moviePage = movieService.page(moviePage,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Movie>()
                    .like(Movie::getTitle, keyword));
        } else {
            moviePage = movieService.page(moviePage);
        }
        model.addAttribute("movies", moviePage.getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/movie-list";
    }

    @GetMapping("/movies/add")
    public String movieAddPage(Model model) {
        model.addAttribute("categories", categoryService.list());
        return "admin/movie-edit";
    }

    @GetMapping("/movies/edit/{id}")
    public String movieEditPage(@PathVariable Long id, Model model) {
        model.addAttribute("movie", movieService.getById(id));
        model.addAttribute("categories", categoryService.list());
        model.addAttribute("currentCategoryIds", movieService.getMovieCategoryIds(id));
        return "admin/movie-edit";
    }

    @PostMapping("/movies/save")
    public String saveMovie(Movie movie, @RequestParam(required = false) List<Long> categoryIds,
                            RedirectAttributes ra) {
        boolean isNew = movie.getId() == null;
        movieService.saveOrUpdate(movie);

        // 处理分类关联
        if (categoryIds != null && !categoryIds.isEmpty()) {
            movieService.updateMovieCategories(movie.getId(), categoryIds);
        }

        ra.addFlashAttribute("msg", isNew ? "电影已添加" : "电影已更新");
        return "redirect:/admin/movies";
    }

    @PostMapping("/movies/delete/{id}")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes ra) {
        movieService.removeById(id);
        ra.addFlashAttribute("msg", "电影已删除");
        return "redirect:/admin/movies";
    }

    /* ==================== 分类管理 ==================== */

    @GetMapping("/categories")
    public String categoryList(@RequestParam(required = false) String keyword, Model model) {
        List<Category> categories;
        if (keyword != null && !keyword.isBlank()) {
            categories = categoryService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
                    .like(Category::getName, keyword)
                    .orderByAsc(Category::getSortOrder));
        } else {
            categories = categoryService.list();
        }
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        return "admin/category-list";
    }

    @PostMapping("/categories/save")
    public String saveCategory(Category category, RedirectAttributes ra) {
        categoryService.saveOrUpdate(category);
        ra.addFlashAttribute("msg", "分类已保存");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        categoryService.removeById(id);
        ra.addFlashAttribute("msg", "分类已删除");
        return "redirect:/admin/categories";
    }
}
