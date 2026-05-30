package com.tjun.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tjun.dto.RecipeDTO;
import com.tjun.model.Recipe;

public interface RecipeService {

    Page<Recipe> list(Long familyId, Integer category, String keyword, int page, int size);

    Recipe getById(Long id);

    Recipe add(RecipeDTO dto, Long creatorId);

    Recipe update(Long id, RecipeDTO dto, Long userId);

    void delete(Long id, Long userId);
}
