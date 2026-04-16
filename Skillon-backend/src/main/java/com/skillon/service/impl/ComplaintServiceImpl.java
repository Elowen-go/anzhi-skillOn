package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Complaint;
import com.skillon.mapper.ComplaintMapper;
import com.skillon.service.ComplaintService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintServiceImpl extends ServiceImpl<ComplaintMapper, Complaint> implements ComplaintService {

    @Override
    public List<Complaint> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getUserId, userId)
                .orderByDesc(Complaint::getCreateTime));
    }

    @Override
    public List<Complaint> getByTargetUserId(Long targetUserId) {
        return list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getTargetUserId, targetUserId)
                .orderByDesc(Complaint::getCreateTime));
    }

    @Override
    public List<Complaint> getByStatus(Integer status) {
        return list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getStatus, status)
                .orderByDesc(Complaint::getCreateTime));
    }
    
    @Override
    public List<Complaint> getByMerchantId(Long merchantId) {
        return getBaseMapper().getByMerchantId(merchantId);
    }

    @Override
    public boolean submitComplaint(Complaint complaint) {
        complaint.setStatus(0);
        complaint.setCreateTime(LocalDateTime.now());
        complaint.setUpdateTime(LocalDateTime.now());
        return save(complaint);
    }

    @Override
    public boolean processComplaint(Long id, Integer status, String processingNotes) {
        Complaint complaint = new Complaint();
        complaint.setId(id);
        complaint.setStatus(status);
        complaint.setProcessingNotes(processingNotes);
        complaint.setUpdateTime(LocalDateTime.now());
        return updateById(complaint);
    }
}
