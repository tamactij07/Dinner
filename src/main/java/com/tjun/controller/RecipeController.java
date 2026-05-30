package com.tjun.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tjun.common.Result;
import com.tjun.common.UserContext;
import com.tjun.dto.RecipeDTO;
import com.tjun.model.Recipe;
import com.tjun.service.RecipeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipe")
@Validated
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    /** 获取菜谱列表（支持分类、搜索、分页） */
    @GetMapping("/list")
    public Result<Page<Recipe>> list(@RequestParam @NotNull Long familyId,
                                     @RequestParam(required = false) Integer category,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return Result.ok(recipeService.list(familyId, category, keyword, page, size));
    }

    /** 获取菜谱详情 */
    @GetMapping("/{id}")
    public Result<Recipe> detail(@PathVariable Long id) {
        return Result.ok(recipeService.getById(id));
    }

    /** 添加菜谱 */
    @PostMapping("/add")
    public Result<Recipe> add(@Valid @RequestBody RecipeDTO dto) {
        Long userId = UserContext.getUserId();
        return Result.ok(recipeService.add(dto, userId));
    }

    /** 更新菜谱 */
    @PutMapping("/{id}")
    public Result<Recipe> update(@PathVariable Long id, @Valid @RequestBody RecipeDTO dto) {
        Long userId = UserContext.getUserId();
        return Result.ok(recipeService.update(id, dto, userId));
    }

    /** 删除菜谱 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        recipeService.delete(id, userId);
        return Result.ok();
    }
}
