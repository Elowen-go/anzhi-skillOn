package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("credit_record")
public class CreditRecord {
    private Long id;
    private Long userId;
    private Integer type; // 1: 技能交换完成, 2: 互评高分, 3: 新用户首单, 4: 其他
    private Integer scoreChange;
    private Integer totalScore;
    private String description;
    private LocalDateTime createTime;
}
