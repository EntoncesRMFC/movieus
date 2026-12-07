package com.movieus.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.movieus.entity.*;
import com.movieus.mapper.AdminMapper;
import com.movieus.mapper.CategoryMapper;
import com.movieus.mapper.CommentMapper;
import com.movieus.mapper.SoundtrackMapper;
import com.movieus.service.*;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminMapper adminMapper;
    private final UserService userService;
    private final MovieService movieService;
    private final CommentMapper comments;
    private final CategoryMapper categories;
    private final SoundtrackMapper tracks;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String doLogin(String username, String password,
                          HttpSession session, RedirectAttributes ra) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin != null && passwordEncoder.matches(password, admin.getPassword())) {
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

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("counts", List.of(Map.entry("用户总数", userService.count()),
            Map.entry("电影总数", movieService.count()), Map.entry("评论总数", comments.selectCount(null))));
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String userList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(required = false) String keyword,
                           Model model) {
        var query = userService.lambdaQuery();
        if (keyword != null && !keyword.isEmpty()) {
            query.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        model.addAttribute("users", query.page(new Page<>(page, 10)).getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/user-list";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.removeById(id);
        return redirect(ra, "users", "用户已删除");
    }

    @GetMapping("/users/edit/{id}")
    public String editUserPage(@PathVariable Long id, Model model) {
        model.addAttribute("editUser", userService.getById(id));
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
        return redirect(ra, "users", "用户信息已更新");
    }

    @GetMapping("/comments")
    public String commentList(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(required = false) String keyword,
                              Model model) {
        var query = new LambdaQueryWrapper<Comment>().like(keyword != null && !keyword.isBlank(), Comment::getContent, keyword)
            .orderByDesc(Comment::getCreateTime);
        model.addAttribute("comments", comments.selectPage(new Page<>(page, 10), query).getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/comment-list";
    }

    @PostMapping("/comments/delete/{id}")
    public String deleteComment(@PathVariable Long id, RedirectAttributes ra) {
        comments.deleteById(id);
        return redirect(ra, "comments", "评论已删除");
    }

    @GetMapping("/movies")
    public String movieList(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(required = false) String keyword,
                            Model model) {
        var query = movieService.lambdaQuery().like(keyword != null && !keyword.isEmpty(), Movie::getTitle, keyword);
        model.addAttribute("movies", query.page(new Page<>(page, 10)).getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/movie-list";
    }

    @GetMapping({"/movies/add", "/movies/edit/{id}"})
    public String movieForm(@PathVariable(required=false) Long id, Model model) {
        if (id != null) {
            model.addAttribute("movie", movieService.getById(id));
            model.addAttribute("currentCategoryIds", movieService.getBaseMapper().categories(id));
        }
        model.addAttribute("categories", categories.selectList(null));
        return "admin/movie-edit";
    }

    @PostMapping("/movies/save")
    public String saveMovie(Movie movie, @RequestParam(required = false) List<Long> categoryIds,
                            RedirectAttributes ra) {
        boolean isNew = movie.getId() == null;
        movieService.saveWithCategories(movie, categoryIds);

        return redirect(ra, "movies", isNew ? "电影已添加" : "电影已更新");
    }

    @PostMapping("/movies/delete/{id}")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes ra) {
        movieService.removeById(id);
        return redirect(ra, "movies", "电影已删除");
    }

    @GetMapping("/categories")
    public String categoryList(@RequestParam(required = false) String keyword, Model model) {
        boolean search = keyword != null && !keyword.isBlank();
        model.addAttribute("categories", categories.selectList(new LambdaQueryWrapper<Category>()
            .like(search, Category::getName, keyword).orderByAsc(search, Category::getSortOrder)));
        model.addAttribute("keyword", keyword);
        return "admin/category-list";
    }

    @PostMapping("/categories/save")
    public String saveCategory(Category category, RedirectAttributes ra) {
        Db.saveOrUpdate(category);
        return redirect(ra, "categories", "分类已保存");
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        categories.deleteById(id);
        return redirect(ra, "categories", "分类已删除");
    }

    @org.springframework.beans.factory.annotation.Value("${app.upload.path:src/main/resources/static/uploads}")
    private String uploadRoot;

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, String>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "covers") String type) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "文件为空"));
        }

        if (!List.of("covers", "videos", "audio").contains(type)) {
            return ResponseEntity.badRequest().body(Map.of("error", "无效的上传类型"));
        }

        try {
            Path dir = Files.createDirectories(Path.of(uploadRoot, type).toAbsolutePath().normalize());

            String ext = org.springframework.util.StringUtils.getFilenameExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID().toString().substring(0, 8) + "_" + System.currentTimeMillis()
                + (ext == null ? "" : "." + ext);
            file.transferTo(dir.resolve(filename));

            String url = "/uploads/" + type + "/" + filename;
            return ResponseEntity.ok(Map.of("url", url, "filename", filename));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "上传失败: " + e.getMessage()));
        }
    }

    @GetMapping("/soundtracks")
    public String soundtrackList(@RequestParam(defaultValue = "1") int page, Model model) {
        var sp = tracks.selectPage(new Page<>(page, 15), new LambdaQueryWrapper<Soundtrack>().orderByDesc(Soundtrack::getId));
        model.addAttribute("soundtracks", sp.getRecords());
        model.addAttribute("currentPage", (int) sp.getCurrent());
        model.addAttribute("totalPages", (int) sp.getPages());
        model.addAttribute("movies", movieService.list());
        return "admin/soundtrack-list";
    }

    @PostMapping("/soundtracks/save")
    public String saveSoundtrack(Soundtrack soundtrack, RedirectAttributes ra) {
        boolean isNew = soundtrack.getId() == null;
        Db.saveOrUpdate(soundtrack);
        return redirect(ra, "soundtracks", isNew ? "主题曲已添加" : "主题曲已更新");
    }

    @PostMapping("/soundtracks/delete/{id}")
    public String deleteSoundtrack(@PathVariable Long id, RedirectAttributes ra) {
        tracks.deleteById(id);
        return redirect(ra, "soundtracks", "主题曲已删除");
    }

    private static String redirect(RedirectAttributes flash, String page, String message) {
        flash.addFlashAttribute("msg", message);
        return "redirect:/admin/" + page;
    }
}
