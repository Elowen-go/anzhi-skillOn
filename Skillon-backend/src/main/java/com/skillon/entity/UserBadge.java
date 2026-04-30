package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_badge")
public class UserBadge {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private Long userId;
    private Long badgeId;
    private Integer isNew;
    private LocalDateTime obtainTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
