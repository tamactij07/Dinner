package com.tjun.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tjun.common.Result;
import com.tjun.common.UserContext;
import com.tjun.dto.OrderCreateDTO;
import com.tjun.model.OrderRecord;
import com.tjun.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@Validated
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** 创建点菜记录 */
    @PostMapping("/create")
    public Result<OrderRecord> create(@Valid @RequestBody OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();
        return Result.ok(orderService.create(dto, userId));
    }

    /** 获取今日点菜列表 */
    @GetMapping("/today")
    public Result<List<OrderRecord>> today(@RequestParam @NotNull Long familyId,
                                           @RequestParam(required = false) Integer mealType) {
        return Result.ok(orderService.getToday(familyId, mealType));
    }

    /** 获取历史点菜记录 */
    @GetMapping("/history")
    public Result<Page<OrderRecord>> history(@RequestParam @NotNull Long familyId,
                                             @RequestParam(required = false) String startDate,
                                             @RequestParam(required = false) String endDate,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.ok(orderService.getHistory(familyId, startDate, endDate, page, size));
    }

    /** 获取最近一周订单列表（所有状态） */
    @GetMapping("/recent")
    public Result<List<OrderRecord>> recent(@RequestParam @NotNull Long familyId) {
        return Result.ok(orderService.getRecent(familyId));
    }

    /** 厨师接单 */
    @PutMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        orderService.acceptOrder(id, userId);
        return Result.ok();
    }

    /** 厨师标记订单完成 */
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        orderService.completeOrder(id, userId);
        return Result.ok();
    }

    /** 厨师驳回订单 */
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        orderService.rejectOrder(id, userId);
        return Result.ok();
    }
}
