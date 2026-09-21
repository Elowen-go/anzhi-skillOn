package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("coupon")
public class Coupon {
    private Long id;
    private Long merchantId;
    private String name;
    private String code;
    /** Stored as a relative path such as coupons/uuid.png. */
    private String imageUrl;
    private Integer type; // 1: 满减券, 2: 折扣券
    private BigDecimal value; // 满减金额或折扣比例
    private BigDecimal minOrderAmount; // 最低订单金额
    private Integer quantity; // 发放数量
    private Integer usedQuantity; // 已使用数量
    private Long viewCount; // 浏览量
    private Integer isRecommend; // 是否推荐：0-否，1-是
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime; // 结束时间
    private Integer status; // 1: 未开始, 2: 进行中, 3: 已结束
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
