package com.tjun.model;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("order_record")
public class OrderRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;
    private LocalDate orderDate;

    /** 餐次: 0=早餐, 1=午餐, 2=晚餐 */
    private Integer mealType;

    /** 菜品id列表 JSON, 例: [1, 3, 5] */
    private String dishIds;

    private Long ordererId;
    private Long chefId;

    /** 状态: 0=待处理, 1=已接单, 2=已完成, 3=已取消 */
    private Integer status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // --- getters / setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFamilyId() { return familyId; }
    public void setFamilyId(Long familyId) { this.familyId = familyId; }
    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public Integer getMealType() { return mealType; }
    public void setMealType(Integer mealType) { this.mealType = mealType; }
    public String getDishIds() { return dishIds; }
    public void setDishIds(String dishIds) { this.dishIds = dishIds; }
    public Long getOrdererId() { return ordererId; }
    public void setOrdererId(Long ordererId) { this.ordererId = ordererId; }
    public Long getChefId() { return chefId; }
    public void setChefId(Long chefId) { this.chefId = chefId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
