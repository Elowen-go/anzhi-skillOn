package com.skillon.service;

import com.skillon.entity.dto.ActivityDTO;

import java.util.List;

public interface ActivityService {
    List<ActivityDTO> getAllActivities();
    List<ActivityDTO> getHotActivities();
    void incrementViewCount(Long id, String type);
}
