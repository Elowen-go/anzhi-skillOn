package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_credit")
public class UserCredit {
    private Long id;
    private Long userId;
    private Integer creditScore;
    private Integer level;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
