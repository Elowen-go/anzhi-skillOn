package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Complaint;

import java.util.List;

public interface ComplaintService extends IService<Complaint> {
    boolean submitComplaint(Complaint complaint);
    List<Complaint> getByUserId(Long userId);
    List<Complaint> getByTargetUserId(Long targetUserId);
    List<Complaint> getByMerchantId(Long merchantId);
    List<Complaint> getByStatus(Integer status);
    boolean processComplaint(Long id, Integer status, String processingNotes);
}
