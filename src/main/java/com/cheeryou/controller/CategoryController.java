package com.cheeryou.controller;

import com.cheeryou.common.Result;
import com.cheeryou.entity.Category;
import com.cheeryou.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cheeryou/category")
public class CategoryController {

    @Autowired private CategoryService categoryService;

    @GetMapping
    public Result<List<Category>> list() {
        return Result.success(categoryService.getEnabled());
    }
}