package com.tjun.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class OrderCreateDTO {

    @NotNull(message = "家庭id不能为空")
    private Long familyId;

    @NotNull(message = "餐次不能为空")
    private Integer mealType;

    @NotEmpty(message = "菜品不能为空")
    private List<Long> dishIds;

    @NotNull(message = "厨师不能为空")
    private Long chefId;

    private String orderDate;  // yyyy-MM-dd, 不传默认当天
    private String remark;

    // --- getters / setters ---

    public Long getFamilyId() { return familyId; }
    public void setFamilyId(Long familyId) { this.familyId = familyId; }
    public Integer getMealType() { return mealType; }
    public void setMealType(Integer mealType) { this.mealType = mealType; }
    public List<Long> getDishIds() { return dishIds; }
    public void setDishIds(List<Long> dishIds) { this.dishIds = dishIds; }
    public Long getChefId() { return chefId; }
    public void setChefId(Long chefId) { this.chefId = chefId; }
    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
