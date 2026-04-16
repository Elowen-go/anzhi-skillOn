package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("skill_exchange_apply")
public class SkillExchangeApply {
    private Long id;
    
    /**
     * 技能交换ID
     */
    private Long skillExchangeId;
    
    /**
     * 申请人ID
     */
    private Long applicantId;
    
    /**
     * 申请说明
     */
    private String applyDescription;
    
    /**
     * 申请状态：0-待处理，1-已接受，2-已拒绝，3-已撤回
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}