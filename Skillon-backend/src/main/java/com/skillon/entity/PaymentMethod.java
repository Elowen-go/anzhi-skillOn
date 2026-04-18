package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 支付方式
 */
@Data
@TableName("payment_method")
public class PaymentMethod {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private String name;
    private Integer type; // 1-微信，2-支付宝，3-银行卡
    private String bankName; // 银行名称（银行卡类型时必填）
    private Integer status; // 0-禁用，1-启用
    private Date createTime;
    private Date updateTime;
}
