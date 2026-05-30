package com.tjun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tjun.mapper.OrderRecordMapper;
import com.tjun.mapper.RecipeMapper;
import com.tjun.mapper.ShoppingListMapper;
import com.tjun.model.OrderRecord;
import com.tjun.model.Recipe;
import com.tjun.model.ShoppingList;
import com.tjun.service.ShoppingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ShoppingServiceImpl implements ShoppingService {

    private final ShoppingListMapper shoppingListMapper;
    private final OrderRecordMapper orderRecordMapper;
    private final RecipeMapper recipeMapper;
    private final ObjectMapper objectMapper;

    public ShoppingServiceImpl(ShoppingListMapper shoppingListMapper,
                               OrderRecordMapper orderRecordMapper,
                               RecipeMapper recipeMapper,
                               ObjectMapper objectMapper) {
        this.shoppingListMapper = shoppingListMapper;
        this.orderRecordMapper = orderRecordMapper;
        this.recipeMapper = recipeMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public List<ShoppingList> generate(Long orderId) {
        // 1. 获取订单
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 2. 解析菜品id列表
        List<Long> dishIds;
        try {
            dishIds = objectMapper.readValue(order.getDishIds(),
                    new TypeReference<List<Long>>() {});
        } catch (Exception e) {
            throw new RuntimeException("解析订单菜品列表失败", e);
        }

        // 3. 清除该订单已生成的旧清单
        shoppingListMapper.delete(
                new LambdaQueryWrapper<ShoppingList>().eq(ShoppingList::getOrderId, orderId));

        // 4. 聚合食材: ingredientName -> {quantity, unit}
        Map<String, ShoppingList> mergeMap = new LinkedHashMap<>();

        for (Long dishId : dishIds) {
            Recipe recipe = recipeMapper.selectById(dishId);
            if (recipe == null || recipe.getIngredients() == null) {
                continue;
            }
            try {
                List<Map<String, Object>> ingredients = objectMapper.readValue(
                        recipe.getIngredients(),
                        new TypeReference<List<Map<String, Object>>>() {});
                for (Map<String, Object> ing : ingredients) {
                    String name = (String) ing.get("name");
                    BigDecimal qty = new BigDecimal(ing.get("quantity").toString());
                    String unit = (String) ing.get("unit");

                    if (mergeMap.containsKey(name)) {
                        ShoppingList exist = mergeMap.get(name);
                        exist.setQuantity(exist.getQuantity().add(qty));
                    } else {
                        ShoppingList item = new ShoppingList();
                        item.setFamilyId(order.getFamilyId());
                        item.setPlanDate(order.getOrderDate());
                        item.setIngredientName(name);
                        item.setQuantity(qty);
                        item.setUnit(unit != null ? unit : "");
                        item.setIsPurchased(0);
                        item.setOrderId(orderId);
                        mergeMap.put(name, item);
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException("解析菜谱食材失败: recipeId=" + dishId, e);
            }
        }

        // 5. 批量插入
        List<ShoppingList> result = new ArrayList<>(mergeMap.values());
        for (ShoppingList item : result) {
            shoppingListMapper.insert(item);
        }
        return result;
    }

    @Override
    @Transactional
    public ShoppingList togglePurchased(Long id) {
        ShoppingList item = shoppingListMapper.selectById(id);
        if (item == null) {
            throw new RuntimeException("食材记录不存在");
        }
        item.setIsPurchased(item.getIsPurchased() == 1 ? 0 : 1);
        shoppingListMapper.updateById(item);
        return item;
    }
}
