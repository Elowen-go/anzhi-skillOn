package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("skill_exchange")
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class SkillExchange {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String title;
    @JsonProperty("iCan")
    private String iCan;
    @JsonProperty("iWant")
    private String iWant;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long categoryId;
    private String tags;
    private String city;
    private String description;
    private Integer learnType;
    private Integer status;
    private Integer viewCount;
    private Integer applyCount;
    private String coverImage;
    private Boolean initiatorCompleted;
    private Boolean applicantCompleted;
    private Boolean initiatorEvaluated;
    private Boolean applicantEvaluated;
    private Integer evaluationStatus;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime completedTime;
}
