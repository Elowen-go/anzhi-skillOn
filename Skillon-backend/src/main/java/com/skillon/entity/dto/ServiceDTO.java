package com.skillon.entity.dto;

import com.skillon.entity.ServiceEntity;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceDTO {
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
    private Integer ratingCount;
    private Integer stock;
    private Boolean isLimited;
    private String createTime;
    private String updateTime;
    
    // 关联的商家信息
    private String merchantName;
    private String merchantAvatar;
    private Long merchantUserId;
    
    public ServiceDTO() {}
    
    public ServiceDTO(ServiceEntity service) {
        this.id = service.getId();
        this.merchantId = service.getMerchantId();
        this.title = service.getTitle();
        this.categoryId = service.getCategoryId();
        this.tags = service.getTags();
        this.price = service.getPrice();
        this.duration = service.getDuration();
        this.description = service.getDescription();
        this.coverImage = service.getCoverImage();
        this.detailImages = service.getDetailImages();
        this.status = service.getStatus();
        this.viewCount = service.getViewCount();
        this.orderCount = service.getOrderCount();
        this.rating = service.getRating();
        this.ratingCount = service.getRatingCount();
        this.stock = service.getStock();
        this.isLimited = service.getIsLimited();
        this.createTime = service.getCreateTime() != null ? service.getCreateTime().toString() : null;
        this.updateTime = service.getUpdateTime() != null ? service.getUpdateTime().toString() : null;
    }
}
