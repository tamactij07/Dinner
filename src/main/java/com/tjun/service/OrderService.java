package com.tjun.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tjun.dto.OrderCreateDTO;
import com.tjun.model.OrderRecord;

import java.util.List;

public interface OrderService {

    OrderRecord create(OrderCreateDTO dto, Long userId);

    List<OrderRecord> getToday(Long familyId, Integer mealType);

    Page<OrderRecord> getHistory(Long familyId, String startDate, String endDate, int page, int size);

    /** 获取最近一周所有订单 */
    List<OrderRecord> getRecent(Long familyId);

    void acceptOrder(Long orderId, Long userId);

    void completeOrder(Long orderId, Long userId);

    void rejectOrder(Long orderId, Long userId);
}
