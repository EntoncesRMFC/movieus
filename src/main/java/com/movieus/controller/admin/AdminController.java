package com.movieus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieus.entity.*;
import com.movieus.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
    private final SoundtrackService soundtrackService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(AdminService adminService, UserService userService,
                           MovieService movieService, CommentService commentService,
                           CategoryService categoryService, SoundtrackService soundtrackService,
                           PasswordEncoder passwordEncoder) {
        this.adminService = adminService;
        this.userService = userService;
        this.movieService = movieService;
        this.commentService = commentService;
        this.categoryService = categoryService;
        this.soundtrackService = soundtrackService;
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

    /* ==================== 文件上传 ==================== */

    @org.springframework.beans.factory.annotation.Value("${app.upload.path:src/main/resources/static/uploads}")
    private String uploadRoot;

    /**
     * 通用文件上传接口
     * @param file  上传文件
     * @param type  目录类型：covers / videos / audio
     * @return { "url": "/uploads/xxx/filename" }
     */
    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, String>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "covers") String type) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "文件为空"));
        }

        // 限制类型
        if (!List.of("covers", "videos", "audio").contains(type)) {
            return ResponseEntity.badRequest().body(Map.of("error", "无效的上传类型"));
        }

        try {
            // 确保目录存在（解析为绝对路径）
            Path dir = Paths.get(uploadRoot, type).toAbsolutePath().normalize();
            Files.createDirectories(dir);

            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString().substring(0, 8) + "_"
                    + System.currentTimeMillis() + ext;

            // 保存文件
            File dest = dir.resolve(filename).toFile();
            file.transferTo(dest);

            String url = "/uploads/" + type + "/" + filename;
            return ResponseEntity.ok(Map.of("url", url, "filename", filename));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "上传失败: " + e.getMessage()));
        }
    }

    /* ==================== 主题曲管理 ==================== */

    @GetMapping("/soundtracks")
    public String soundtrackList(@RequestParam(defaultValue = "1") int page, Model model) {
        Page<Soundtrack> sp = new Page<>(page, 15);
        sp = soundtrackService.page(sp,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Soundtrack>()
                        .orderByDesc(Soundtrack::getId));
        model.addAttribute("soundtracks", sp.getRecords());
        model.addAttribute("currentPage", (int) sp.getCurrent());
        model.addAttribute("totalPages", (int) sp.getPages());
        model.addAttribute("movies", movieService.list());
        return "admin/soundtrack-list";
    }

    @PostMapping("/soundtracks/save")
    public String saveSoundtrack(Soundtrack soundtrack, RedirectAttributes ra) {
        boolean isNew = soundtrack.getId() == null;
        soundtrackService.saveOrUpdate(soundtrack);
        ra.addFlashAttribute("msg", isNew ? "主题曲已添加" : "主题曲已更新");
        return "redirect:/admin/soundtracks";
    }

    @PostMapping("/soundtracks/delete/{id}")
    public String deleteSoundtrack(@PathVariable Long id, RedirectAttributes ra) {
        soundtrackService.removeById(id);
        ra.addFlashAttribute("msg", "主题曲已删除");
        return "redirect:/admin/soundtracks";
    }
}
