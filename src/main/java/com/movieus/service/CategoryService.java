package com.movieus.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Category;
import com.movieus.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {
}
