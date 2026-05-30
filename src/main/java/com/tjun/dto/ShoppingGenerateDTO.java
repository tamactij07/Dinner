package com.tjun.dto;

import jakarta.validation.constraints.NotNull;

public class ShoppingGenerateDTO {

    @NotNull(message = "订单id不能为空")
    private Long orderId;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
}
