package com.skillon.entity.dto;

import lombok.Data;

@Data
public class SkillExchangeMatchDTO {

    private SkillExchangeDTO skillExchange;
    private double matchScore;
    private String matchReason;
    private String skillMatchReason;
    private String locationMatchReason;
    private String categoryMatchReason;
    private boolean isSkillMatch;
    private boolean isLocationMatch;
    private boolean isCategoryMatch;
    private Long sourceSkillExchangeId;
    private String sourceSkillTitle;
    private String sourceICan;
    private String sourceIWant;
}
