package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("merchant")
public class Merchant {
    private Long id;
    private Long userId;
    private String merchantName;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String businessLicense;
    private String description;
    private String businessHours; // 营业时间
    private String announcement; // 店铺公告
    private String address; // 店铺地址
    private String logo; // 店铺 logo
    private Integer status;
    private Integer isEnabled; // 是否启用：1-启用，0-禁用
    private BigDecimal rating; // 商家评分
    private Integer ratingCount; // 评价数量
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}