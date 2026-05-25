package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Category;
import com.inventory.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public PageResult<Category> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<Category> result = categoryRepository.findAll(pageRequest);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在: id=" + id));
    }

    public Category create(Category category) {
        return categoryRepository.save(category);
    }

    public Category update(Long id, Category updated) {
        Category existing = getById(id);
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getParentId() != null) {
            existing.setParentId(updated.getParentId());
        }
        if (updated.getSortOrder() != null) {
            existing.setSortOrder(updated.getSortOrder());
        }
        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        Category category = getById(id);
        categoryRepository.delete(category);
    }

    public List<Category> getTree() {
        List<Category> all = categoryRepository.findAll();
        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .sorted(Comparator.comparingInt(c -> c.getSortOrder() != null ? c.getSortOrder() : 0))
                .collect(Collectors.toList());

        Map<Long, List<Category>> childrenMap = all.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() != 0)
                .collect(Collectors.groupingBy(Category::getParentId));

        return buildTree(roots, childrenMap);
    }

    private List<Category> buildTree(List<Category> parents, Map<Long, List<Category>> childrenMap) {
        List<Category> result = new ArrayList<>();
        for (Category parent : parents) {
            result.add(parent);
            List<Category> children = childrenMap.getOrDefault(parent.getId(), Collections.emptyList());
            children.sort(Comparator.comparingInt(c -> c.getSortOrder() != null ? c.getSortOrder() : 0));
            result.addAll(buildTree(children, childrenMap));
        }
        return result;
    }
}
