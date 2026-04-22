package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.dto.ActivityDTO;
import com.skillon.service.ActivityService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/activities")
public class ActivityController {

    @Resource
    private ActivityService activityService;

    @GetMapping("/all")
    public Response<List<ActivityDTO>> getAllActivities() {
        return Response.success(activityService.getAllActivities());
    }

    @GetMapping("/hot")
    public Response<List<ActivityDTO>> getHotActivities() {
        return Response.success(activityService.getHotActivities());
    }

    @PostMapping("/view")
    public Response<Void> incrementViewCount(@RequestParam Long id, @RequestParam String type) {
        activityService.incrementViewCount(id, type);
        return Response.success();
    }
}
