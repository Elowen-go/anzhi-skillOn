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

    /**
     * 获取所有活动
     * @return 所有活动的DTO列表
     */
    @GetMapping("/all")
    public Response<List<ActivityDTO>> getAllActivities() {
        return Response.success(activityService.getAllActivities());
    }

    /**
     * 获取热门活动
     * @return 热门活动的DTO列表
     */
    @GetMapping("/hot")
    public Response<List<ActivityDTO>> getHotActivities() {
        return Response.success(activityService.getHotActivities());
    }

    /**
     * 增加活动浏览次数
     * @param id 活动ID
     * @param type 活动类型（service或skill_exchange）
     * @return 成功响应
     */
    @PostMapping("/view")
    public Response<Void> incrementViewCount(@RequestParam Long id, @RequestParam String type) {
        activityService.incrementViewCount(id, type);
        return Response.success();
    }
}
