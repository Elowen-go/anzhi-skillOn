
package com.skillon.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BadgeDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    private String description;
    private String iconActive;
    private String iconInactive;
    private Integer type;
    private String conditionType;
    private Integer conditionValue;
    private Integer sort;
    private Boolean obtained;
    private LocalDateTime obtainTime;
}
