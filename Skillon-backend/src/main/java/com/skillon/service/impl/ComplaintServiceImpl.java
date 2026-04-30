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
    
    /**
     * 根据用户ID获取所有投诉
     * @param userId 用户ID
     * @return 投诉列表
     */
    @Override
    public List<Complaint> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getUserId, userId)
                .orderByDesc(Complaint::getCreateTime));
    }

    /**
     * 根据目标用户ID获取所有投诉
     * @param targetUserId 目标用户ID
     * @return 投诉列表
     */
    @Override
    public List<Complaint> getByTargetUserId(Long targetUserId) {
        return list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getTargetUserId, targetUserId)
                .orderByDesc(Complaint::getCreateTime));
    }

    /**
     * 根据投诉状态获取所有投诉
     * @param status 投诉状态
     * @return 投诉列表
     */
    @Override
    public List<Complaint> getByStatus(Integer status) {
        return list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getStatus, status)
                .orderByDesc(Complaint::getCreateTime));
    }

    /**
     * 根据商户ID获取所有投诉
     * @param merchantId 商户ID
     * @return 投诉列表
     */
    @Override
    public List<Complaint> getByMerchantId(Long merchantId) {
        return getBaseMapper().getByMerchantId(merchantId);
    }

    /**
     * 提交投诉
     * @param complaint 投诉信息
     * @return 是否提交成功
     */
    @Override
    public boolean submitComplaint(Complaint complaint) {
        complaint.setStatus(0);
        complaint.setCreateTime(LocalDateTime.now());
        complaint.setUpdateTime(LocalDateTime.now());
        return save(complaint);
    }

    /**
     * 处理投诉
     * @param id 投诉ID
     * @param status 处理状态
     * @param processingNotes 处理备注
     * @return 是否处理成功
     */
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
