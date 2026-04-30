
package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("badge")
public class Badge {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    private String description;
    private String icon;
    private String iconActive;
    private String iconInactive;
    private Integer type;
    private String conditionType;
    private Integer conditionValue;
    private Integer sort;
    private Integer isActive;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
