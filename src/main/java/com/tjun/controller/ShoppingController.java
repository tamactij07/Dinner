package com.tjun.controller;

import com.tjun.common.Result;
import com.tjun.dto.ShoppingGenerateDTO;
import com.tjun.model.ShoppingList;
import com.tjun.service.ShoppingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shopping")
public class ShoppingController {

    private final ShoppingService shoppingService;

    public ShoppingController(ShoppingService shoppingService) {
        this.shoppingService = shoppingService;
    }

    /** 根据订单生成食材清单 */
    @PostMapping("/generate")
    public Result<List<ShoppingList>> generate(@Valid @RequestBody ShoppingGenerateDTO dto) {
        return Result.ok(shoppingService.generate(dto.getOrderId()));
    }

    /** 切换购买状态 */
    @PutMapping("/{id}/toggle")
    public Result<ShoppingList> togglePurchased(@PathVariable Long id) {
        return Result.ok(shoppingService.togglePurchased(id));
    }
}
