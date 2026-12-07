package com.movieus.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieus.entity.Admin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieus.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/account")
@RequiredArgsConstructor
public class AdminAccountController {
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        boolean search = keyword != null && !keyword.isBlank();
        var admins = adminMapper.selectPage(new Page<>(page, 10), new LambdaQueryWrapper<Admin>()
            .like(search, Admin::getUsername, keyword).orderByDesc(search, Admin::getCreateTime));
        model.addAttribute("admins", admins.getRecords());
        model.addAttribute("keyword", keyword);
        return "admin/account-list";
    }

    @PostMapping("/save")
    public String save(Admin admin, RedirectAttributes ra) {
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        adminMapper.insert(admin);
        ra.addFlashAttribute("msg", "管理员账号已创建");
        return "redirect:/admin/account";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        adminMapper.deleteById(id);
        ra.addFlashAttribute("msg", "管理员账号已删除");
        return "redirect:/admin/account";
    }
}
