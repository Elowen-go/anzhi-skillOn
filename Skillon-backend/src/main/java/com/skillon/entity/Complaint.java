package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("complaint")
public class Complaint {
    private Long id;
    private Long userId;
    private Long targetUserId;
    private Long merchantId;
    private String orderId;
    private String content;
    private String evidence;
    private Integer status;
    private Integer complaintType; // 0-服务投诉（商家处理），1-对商家的投诉（管理员处理）
    private String processingNotes;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
