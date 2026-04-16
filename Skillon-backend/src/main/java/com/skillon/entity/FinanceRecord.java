package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("finance_record")
public class FinanceRecord {
    private Long id;
    private Long merchantId;
    private Integer type; // 1: 收入, 2: 提现, 3: 退款
    private BigDecimal amount;
    private Integer status; // 1: 待处理, 2: 已完成, 3: 失败
    private String orderNo;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}