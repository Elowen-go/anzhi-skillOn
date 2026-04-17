package com.skillon.controller;

import com.skillon.entity.Complaint;
import com.skillon.entity.Response;
import com.skillon.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 投诉控制器
 */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 提交投诉
     * @param complaint 投诉实体
     * @return 是否提交成功或错误信息
     */
    @PostMapping
    public Response<Boolean> submitComplaint(@RequestBody Complaint complaint) {
        boolean result = complaintService.submitComplaint(complaint);
        return Response.success(result);
    }


    /**
     * 获取用户提交的投诉列表
     * @param userId 用户ID
     * @return 投诉实体列表
     */
    @GetMapping("/user/{userId}")
    public Response<List<Complaint>> getByUserId(@PathVariable Long userId) {
        List<Complaint> complaints = complaintService.getByUserId(userId);
        return Response.success(complaints);
    }

    /**
     * 获取用户接收的投诉列表
     * @param targetUserId 目标用户ID
     * @return 投诉实体列表
     */
    @GetMapping("/target/{targetUserId}")
    public Response<List<Complaint>> getByTargetUserId(@PathVariable Long targetUserId) {
        List<Complaint> complaints = complaintService.getByTargetUserId(targetUserId);
        return Response.success(complaints);
    }


    /**
     * 获取投诉状态列表
     * @param status 投诉状态
     * @return 投诉实体列表
     */
    @GetMapping("/status/{status}")
    public Response<List<Complaint>> getByStatus(@PathVariable Integer status) {
        List<Complaint> complaints = complaintService.getByStatus(status);
        return Response.success(complaints);
    }


    /**
     * 处理投诉
     * @param id 投诉ID
     * @param status 投诉状态
     * @param processingNotes 处理备注
     * @return 是否处理成功或错误信息
     */
    @PutMapping("/process/{id}")
    public Response<Boolean> processComplaint(@PathVariable Long id, @RequestParam Integer status, @RequestParam String processingNotes) {
        boolean result = complaintService.processComplaint(id, status, processingNotes);
        return Response.success(result);
    }

    /**
     * 获取投诉详情
     * @param id 投诉ID
     * @return 投诉实体或错误信息
     */
    @GetMapping("/{id}")
    public Response<Complaint> getById(@PathVariable Long id) {
        Complaint complaint = complaintService.getById(id);
        return Response.success(complaint);
    }

    /**
     * 删除投诉
     * @param id 投诉ID
     * @return 是否删除成功或错误信息
     */
    @DeleteMapping("/{id}")
    public Response<Boolean> delete(@PathVariable Long id) {
        boolean result = complaintService.removeById(id);
        return Response.success(result);
    }
    
    @GetMapping("/merchant/{merchantId}")
    public Response<List<Complaint>> getByMerchantId(@PathVariable Long merchantId) {
        List<Complaint> complaints = complaintService.getByMerchantId(merchantId);
        return Response.success(complaints);
    }
}
