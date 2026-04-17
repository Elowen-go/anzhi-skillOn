package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_coupon")
public class UserCoupon {
    private Long id;
    private Long userId;
    private Long couponId;
    private LocalDateTime claimTime;
    private Integer status; // 0-未使用，1-已使用，2-已过期
    private LocalDateTime usedTime;
    private Long orderId;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
