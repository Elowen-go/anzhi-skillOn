package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private Long userId;
    private String username;
    private String operation;
    private String ipAddress;
    private String requestMethod;
    private String requestUrl;
    private Integer status;
    private LocalDateTime createTime;
}
