package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请表
 */
@Data
@TableName("withdrawal_apply")
public class WithdrawalApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long merchantId;

    private BigDecimal amount;

    private Integer status; // 0-待处理，1-已通过，2-已拒绝

    private String bankName;

    private String bankAccount;

    private String accountName;

    private String processingNotes;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
