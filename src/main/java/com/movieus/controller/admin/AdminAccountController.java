package com.movieus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieus.entity.Admin;
import com.movieus.service.AdminService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/account")
public class AdminAccountController {

    private final AdminService adminService;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountController(AdminService adminService, PasswordEncoder passwordEncoder) {
        this.adminService = adminService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<Admin> adminPage;
        if (keyword != null && !keyword.isBlank()) {
            adminPage = adminService.page(new Page<>(page, 10),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Admin>()
                    .like(Admin::getUsername, keyword)
                    .orderByDesc(Admin::getCreateTime));
        } else {
            adminPage = adminService.page(new Page<>(page, 10));
        }
        model.addAttribute("admins", adminPage.getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/account-list";
    }

    @PostMapping("/save")
    public String save(Admin admin, RedirectAttributes ra) {
        // 加密密码
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        adminService.save(admin);
        ra.addFlashAttribute("msg", "管理员账号已创建");
        return "redirect:/admin/account";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        adminService.removeById(id);
        ra.addFlashAttribute("msg", "管理员账号已删除");
        return "redirect:/admin/account";
    }
}
