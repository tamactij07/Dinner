package com.tjun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tjun.dto.RecipeDTO;
import com.tjun.mapper.RecipeMapper;
import com.tjun.mapper.UserFamilyMapper;
import com.tjun.model.Recipe;
import com.tjun.model.UserFamily;
import com.tjun.service.RecipeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeMapper recipeMapper;
    private final UserFamilyMapper userFamilyMapper;

    public RecipeServiceImpl(RecipeMapper recipeMapper, UserFamilyMapper userFamilyMapper) {
        this.recipeMapper = recipeMapper;
        this.userFamilyMapper = userFamilyMapper;
    }

    @Override
    public Page<Recipe> list(Long familyId, Integer category, String keyword,
                             int page, int size) {
        LambdaQueryWrapper<Recipe> wrapper = new LambdaQueryWrapper<Recipe>()
                .eq(Recipe::getFamilyId, familyId);

        if (category != null) {
            wrapper.eq(Recipe::getCategory, category);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Recipe::getName, keyword);
        }
        wrapper.orderByDesc(Recipe::getCreateTime);

        return recipeMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Recipe getById(Long id) {
        Recipe recipe = recipeMapper.selectById(id);
        if (recipe == null) {
            throw new RuntimeException("菜谱不存在");
        }
        return recipe;
    }

    @Override
    @Transactional
    public Recipe add(RecipeDTO dto, Long creatorId) {
        Recipe recipe = new Recipe();
        recipe.setName(dto.getName());
        recipe.setCategory(dto.getCategory());
        recipe.setImage(dto.getImage());
        recipe.setSteps(dto.getSteps());
        recipe.setIngredients(dto.getIngredients());
        recipe.setCookMinutes(dto.getCookMinutes());
        recipe.setDifficulty(dto.getDifficulty());
        recipe.setFamilyId(dto.getFamilyId());
        recipe.setCreatorId(creatorId);

        recipeMapper.insert(recipe);
        return recipe;
    }

    @Override
    @Transactional
    public Recipe update(Long id, RecipeDTO dto, Long userId) {
        Recipe recipe = recipeMapper.selectById(id);
        if (recipe == null) {
            throw new RuntimeException("菜谱不存在");
        }
        if (!isAdmin(recipe.getFamilyId(), userId)) {
            throw new RuntimeException("仅管理员可修改菜谱");
        }

        recipe.setName(dto.getName());
        recipe.setCategory(dto.getCategory());
        recipe.setImage(dto.getImage());
        recipe.setSteps(dto.getSteps());
        recipe.setIngredients(dto.getIngredients());
        recipe.setCookMinutes(dto.getCookMinutes());
        recipe.setDifficulty(dto.getDifficulty());
        // familyId 不允许修改

        recipeMapper.updateById(recipe);
        return recipe;
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Recipe recipe = recipeMapper.selectById(id);
        if (recipe == null) {
            throw new RuntimeException("菜谱不存在");
        }
        if (!isAdmin(recipe.getFamilyId(), userId)) {
            throw new RuntimeException("仅管理员可删除菜谱");
        }
        recipeMapper.deleteById(id);
    }

    private boolean isAdmin(Long familyId, Long userId) {
        if (familyId == null) return false;
        UserFamily uf = userFamilyMapper.selectOne(
                new LambdaQueryWrapper<UserFamily>()
                        .eq(UserFamily::getUserId, userId)
                        .eq(UserFamily::getFamilyId, familyId));
        return uf != null && uf.getRole() != null && uf.getRole() == 1;
    }
}
