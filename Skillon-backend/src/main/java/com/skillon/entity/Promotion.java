package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("promotion")
public class Promotion {
    private Long id;
    private Long merchantId;
    private String name;
    private String description;
    private Integer type; // 1: 限时折扣, 2: 买一送一, 3: 满减
    private BigDecimal discount; // 折扣比例
    private BigDecimal minSpend; // 最低消费
    private BigDecimal maxDiscount; // 最大折扣金额
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime; // 结束时间
    private Integer status; // 1: 未开始, 2: 进行中, 3: 已结束
    private Long viewCount; // 浏览量
    private Integer isRecommend; // 是否推荐：0-否，1-是
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}