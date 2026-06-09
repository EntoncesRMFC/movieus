package com.movieus.controller;

import com.movieus.service.CategoryService;
import com.movieus.service.SoundtrackService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 主题曲控制器
 */
@Controller
@RequestMapping("/soundtrack")
public class SoundtrackController {

    private final SoundtrackService soundtrackService;
    private final CategoryService categoryService;

    public SoundtrackController(SoundtrackService soundtrackService,
                                CategoryService categoryService) {
        this.soundtrackService = soundtrackService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("soundtracks", soundtrackService.getAll());
        model.addAttribute("categories", categoryService.list());
        return "soundtrack/list";
    }
}
