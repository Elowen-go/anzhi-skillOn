package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("refund")
public class Refund {
    private Long id;
    private Long orderId;
    private Long userId;
    private String reason;
    private Integer status;
    private String processingNotes;
    /** 0-待商家反馈，1-同意，2-有异议；历史退款记录允许为空 */
    private Integer merchantStatus;
    private String merchantNotes;
    private LocalDateTime merchantRespondedAt;
    @TableField(exist = false)
    private String orderNo;
    @TableField(exist = false)
    private String serviceName;
    @TableField(exist = false)
    private java.math.BigDecimal orderAmount;
    @TableField(exist = false)
    private String customerName;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
