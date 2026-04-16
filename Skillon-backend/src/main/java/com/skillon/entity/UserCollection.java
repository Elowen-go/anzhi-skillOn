package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("collection")
public class UserCollection {
    private Long id;
    private Long userId;
    private Long serviceId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
