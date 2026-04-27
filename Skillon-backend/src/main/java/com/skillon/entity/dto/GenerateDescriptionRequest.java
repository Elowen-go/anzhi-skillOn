package com.skillon.entity.dto;

import lombok.Data;

@Data
public class GenerateDescriptionRequest {
    
    private String iCan;
    
    private String iWant;
    
    private Long categoryId;
    
    private String city;
    
    private Integer learnType;
    
    private String style = "detailed";
}
