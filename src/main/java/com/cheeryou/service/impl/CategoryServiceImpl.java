package com.cheeryou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cheeryou.entity.Category;
import com.cheeryou.entity.Post;
import com.cheeryou.mapper.CategoryMapper;
import com.cheeryou.mapper.PostMapper;
import com.cheeryou.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired private CategoryMapper categoryMapper;
    @Autowired private PostMapper postMapper;

    @Override
    public List<Category> getAll() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
    }

    @Override
    public Category getById(Long id) {
        return categoryMapper.selectById(id);
    }

    @Override
    public void create(String name, String icon, Integer sortOrder) {
        Category conflict = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>().eq(Category::getSortOrder, sortOrder).last("limit 1"));
        if (conflict != null) {
            Integer maxSort = categoryMapper.selectOne(
                    new LambdaQueryWrapper<Category>().orderByDesc(Category::getSortOrder).last("limit 1")).getSortOrder();
            conflict.setSortOrder(maxSort + 1);
            categoryMapper.updateById(conflict);
        }
        Category c = new Category();
        c.setName(name);
        c.setIcon(icon);
        c.setSortOrder(sortOrder);
        c.setStatus(1);
        categoryMapper.insert(c);
    }

    @Override
    public void update(Long id, String name, String icon, Integer sortOrder, Integer status) {
        Category conflict = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getSortOrder, sortOrder)
                        .ne(Category::getId, id)
                        .last("limit 1"));
        if (conflict != null) {
            Category current = categoryMapper.selectById(id);
            conflict.setSortOrder(current.getSortOrder());
            categoryMapper.updateById(conflict);
        }
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setIcon(icon);
        c.setSortOrder(sortOrder);
        c.setStatus(status);
        categoryMapper.updateById(c);
        Post post = new Post();
        post.setStatus(status == 0 ? 0 : 1);
        postMapper.update(post, new LambdaQueryWrapper<Post>().eq(Post::getCategoryId, id));
    }

    @Override
    public void delete(Long id) {
        Post post = new Post();
        post.setStatus(0);
        postMapper.update(post, new LambdaQueryWrapper<Post>().eq(Post::getCategoryId, id));
        Category cat = new Category();
        cat.setId(id);
        cat.setStatus(0);
        categoryMapper.updateById(cat);
    }

    @Override
    public List<Category> getEnabled() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().eq(Category::getStatus, 1).orderByAsc(Category::getSortOrder));
    }
}