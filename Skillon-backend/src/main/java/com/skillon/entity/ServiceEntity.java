package com.skillon.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("service")
public class ServiceEntity {
    private Long id;
    private Long merchantId;
    private String title;
    private Long categoryId;
    private String tags;
    private BigDecimal price;
    private Integer duration;
    private String description;
    private String coverImage;
    private String detailImages;
    private Integer status;
    private Integer viewCount;
    private Integer orderCount;
    private BigDecimal rating;
    private Integer ratingCount; // 评价数量
    private Integer stock;
    private Boolean isLimited;
    
    // 乐观锁版本号字段
    @Version
    private Integer version;
    
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}