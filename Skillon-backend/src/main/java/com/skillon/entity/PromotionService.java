package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("promotion_service")
public class PromotionService {
    private Long id;
    private Long promotionId;
    private Long serviceId;
}