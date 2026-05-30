package com.tjun.service;

import com.tjun.model.ShoppingList;

import java.util.List;

public interface ShoppingService {

    /** 根据订单生成食材清单 */
    List<ShoppingList> generate(Long orderId);

    /** 切换购买状态 */
    ShoppingList togglePurchased(Long id);
}
