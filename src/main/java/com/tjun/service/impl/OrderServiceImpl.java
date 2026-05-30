package com.tjun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tjun.dto.OrderCreateDTO;
import com.tjun.mapper.OrderRecordMapper;
import com.tjun.model.OrderRecord;
import com.tjun.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRecordMapper orderRecordMapper;
    private final ObjectMapper objectMapper;

    public OrderServiceImpl(OrderRecordMapper orderRecordMapper, ObjectMapper objectMapper) {
        this.orderRecordMapper = orderRecordMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public OrderRecord create(OrderCreateDTO dto, Long userId) {
        OrderRecord order = new OrderRecord();
        order.setFamilyId(dto.getFamilyId());
        order.setMealType(dto.getMealType());

        // dishIds JSON 序列化
        try {
            order.setDishIds(objectMapper.writeValueAsString(dto.getDishIds()));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化菜品列表失败", e);
        }

        // 日期默认当天
        if (dto.getOrderDate() != null && !dto.getOrderDate().isBlank()) {
            order.setOrderDate(LocalDate.parse(dto.getOrderDate()));
        } else {
            order.setOrderDate(LocalDate.now());
        }

        order.setOrdererId(userId);
        order.setChefId(dto.getChefId());
        order.setStatus(0); // 待处理
        order.setRemark(dto.getRemark() != null ? dto.getRemark() : "");

        orderRecordMapper.insert(order);
        return order;
    }

    @Override
    public List<OrderRecord> getToday(Long familyId, Integer mealType) {
        LambdaQueryWrapper<OrderRecord> wrapper = new LambdaQueryWrapper<OrderRecord>()
                .eq(OrderRecord::getFamilyId, familyId)
                .eq(OrderRecord::getOrderDate, LocalDate.now());

        if (mealType != null) {
            wrapper.eq(OrderRecord::getMealType, mealType);
        }
        wrapper.orderByDesc(OrderRecord::getCreateTime);

        return orderRecordMapper.selectList(wrapper);
    }

    @Override
    public Page<OrderRecord> getHistory(Long familyId, String startDate, String endDate,
                                        int page, int size) {
        LambdaQueryWrapper<OrderRecord> wrapper = new LambdaQueryWrapper<OrderRecord>()
                .eq(OrderRecord::getFamilyId, familyId);

        if (startDate != null && !startDate.isBlank()) {
            wrapper.ge(OrderRecord::getOrderDate, LocalDate.parse(startDate));
        }
        if (endDate != null && !endDate.isBlank()) {
            wrapper.le(OrderRecord::getOrderDate, LocalDate.parse(endDate));
        }

        wrapper.orderByDesc(OrderRecord::getOrderDate)
               .orderByDesc(OrderRecord::getCreateTime);

        return orderRecordMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public List<OrderRecord> getRecent(Long familyId) {
        LambdaQueryWrapper<OrderRecord> wrapper = new LambdaQueryWrapper<OrderRecord>()
                .eq(OrderRecord::getFamilyId, familyId)
                .ge(OrderRecord::getOrderDate, LocalDate.now().minusDays(7))
                .orderByDesc(OrderRecord::getCreateTime);
        return orderRecordMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void acceptOrder(Long orderId, Long userId) {
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!userId.equals(order.getChefId())) {
            throw new RuntimeException("只有指定厨师才能接单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("只能对待处理订单进行接单");
        }
        order.setStatus(1);
        orderRecordMapper.updateById(order);
    }

    @Override
    @Transactional
    public void completeOrder(Long orderId, Long userId) {
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!userId.equals(order.getChefId())) {
            throw new RuntimeException("只有指定厨师才能完成订单");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("只能对已接单订单进行完成");
        }
        order.setStatus(2);
        orderRecordMapper.updateById(order);
    }

    @Override
    @Transactional
    public void rejectOrder(Long orderId, Long userId) {
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!userId.equals(order.getChefId())) {
            throw new RuntimeException("只有指定厨师才能驳回订单");
        }
        order.setStatus(3);
        orderRecordMapper.updateById(order);
    }
}
