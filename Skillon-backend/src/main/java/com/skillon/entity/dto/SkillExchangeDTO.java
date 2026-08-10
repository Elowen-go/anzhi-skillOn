package com.skillon.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.skillon.entity.SkillExchange;
import lombok.Data;

@Data
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class SkillExchangeDTO {
    private Long id;
    private Long userId;
    private String title;
    @JsonProperty("iCan")
    private String iCan;
    @JsonProperty("iWant")
    private String iWant;
    private Long categoryId;
    private String tags;
    private String city;
    private String description;
    private Integer learnType;
    private Integer status;
    private Integer viewCount;
    private Integer applyCount;
    private String coverImage;
    private String createTime;
    private String updateTime;
    
    // 关联的用户信息
    private String username;
    private String userAvatar;
    private String userNickname;
    
    // 关联的分类信息
    private String categoryName;
    
    public SkillExchangeDTO() {}
    
    public SkillExchangeDTO(SkillExchange skillExchange) {
        this.id = skillExchange.getId();
        this.userId = skillExchange.getUserId();
        this.title = skillExchange.getTitle();
        this.iCan = skillExchange.getICan();
        this.iWant = skillExchange.getIWant();
        this.categoryId = skillExchange.getCategoryId();
        this.tags = skillExchange.getTags();
        this.city = skillExchange.getCity();
        this.description = skillExchange.getDescription();
        this.learnType = skillExchange.getLearnType();
        this.status = skillExchange.getStatus();
        this.viewCount = skillExchange.getViewCount();
        this.applyCount = skillExchange.getApplyCount();
        this.coverImage = skillExchange.getCoverImage();
        this.createTime = skillExchange.getCreateTime() != null ? skillExchange.getCreateTime().toString() : null;
        this.updateTime = skillExchange.getUpdateTime() != null ? skillExchange.getUpdateTime().toString() : null;
    }
}
