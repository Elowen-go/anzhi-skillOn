package com.skillon.entity.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    private Long id;
    private String type; // "promotion" 或 "coupon"
    private String name;
    private String description;
    private String coverImage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal discount; // 折扣比例
    private BigDecimal value; // 优惠券金额
    private Long merchantId;
    private String merchantName;
    private String merchantAvatar;
    private Long viewCount;
    private Integer claimCount;
    private Double hotScore;
}
