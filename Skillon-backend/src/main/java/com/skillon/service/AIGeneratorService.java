package com.skillon.service;

import com.skillon.entity.dto.GenerateDescriptionRequest;
import com.skillon.entity.dto.GenerateDescriptionResponse;

public interface AIGeneratorService {
    
    GenerateDescriptionResponse generateDescription(GenerateDescriptionRequest request);
}
