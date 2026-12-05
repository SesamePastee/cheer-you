package com.cheeryou.service;

import com.cheeryou.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> getAll();
    List<Category> getEnabled();
    Category getById(Long id);
    void create(String name, String icon, Integer sortOrder);
    void update(Long id, String name, String icon, Integer sortOrder, Integer status);
    void delete(Long id);
}