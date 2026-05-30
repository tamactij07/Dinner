package com.tjun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tjun.model.Recipe;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RecipeMapper extends BaseMapper<Recipe> {
}
