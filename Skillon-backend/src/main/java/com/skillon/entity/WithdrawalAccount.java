package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 提现账户
 */
@Data
@TableName("withdrawal_account")
public class WithdrawalAccount {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Integer accountType; // 1-银行卡，2-支付宝，3-微信
    private String accountName;
    private String accountNumber;
    private String bankName; // 银行名称（银行卡类型时必填）
    private Integer status; // 0-禁用，1-启用
    private Integer isDefault; // 0-否，1-是
    private Date createTime;
    private Date updateTime;
}
