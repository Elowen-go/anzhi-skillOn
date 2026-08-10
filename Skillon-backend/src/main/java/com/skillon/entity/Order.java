package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long merchantId;
    private Long serviceId;
    private BigDecimal price;
    private Integer status;
    private Integer paymentMethod;
    private LocalDateTime paymentTime;
    private String tradeNo;
    private LocalDateTime serviceTime;
    private LocalDateTime applyCompleteTime;
    private Integer isEvaluated;
    private Integer serviceMethod;
    private String serviceAddress;
    private String contactName;
    private String contactPhone;
    private String remark;
    private String refundReason;
    private Long userCouponId;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
