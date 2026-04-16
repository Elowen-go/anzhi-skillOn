package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("skill_exchange_evaluation")
public class SkillExchangeEvaluation {
    private Long id;
    private Long skillExchangeId;
    private Long evaluatorId;
    private Long evaluateeId;
    private Integer rating;
    private String comment;
    private LocalDateTime createTime;
}
