package com.skillon.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.SkillExchangeApply;

import java.util.List;

public interface SkillExchangeService extends IService<SkillExchange> {
    SkillExchange createSkillExchange(SkillExchange skillExchange);
    List<SkillExchange> getSkillExchangesByUserId(Long userId);
    Page<SkillExchange> searchSkillExchanges(String keyword, Long categoryId, String city, String sort, int page, int size);
    List<SkillExchange> getSkillExchangesByCity(String city);
    List<String> getAvailableCities();
    SkillExchange applySkillExchange(Long skillExchangeId, Long applicantId, String applyDescription);
    List<SkillExchangeApply> getApplicationsBySkillExchangeId(Long skillExchangeId);
    SkillExchangeApply getApplicationById(Long applicationId);
    boolean acceptApplication(Long applicationId);
    boolean rejectApplication(Long applicationId);
    boolean withdrawApplication(Long applicationId);
    SkillExchange updateSkillExchange(SkillExchange skillExchange);
    boolean deleteSkillExchange(Long skillExchangeId);
    List<SkillExchangeApply> getApplicationsByApplicantId(Long applicantId);
    List<SkillExchange> matchSkillExchanges(Long userId, String userSkills, String userCity);
    boolean completeSkillExchange(Long skillExchangeId, Long userId);
    boolean evaluateSkillExchange(Long skillExchangeId, Long evaluatorId, Long evaluateeId, Integer rating, String comment);
    boolean hasEvaluated(Long skillExchangeId, Long userId);
    boolean incrementViewCount(Long skillExchangeId);
    // 管理员接口
    Page<SkillExchange> adminGetAllSkillExchanges(String keyword, Integer status, int page, int size);
    Page<SkillExchangeApply> adminGetAllApplications(String keyword, Integer status, int page, int size);
    boolean adminDeleteSkillExchange(Long skillExchangeId);
    boolean adminUpdateSkillExchangeStatus(Long skillExchangeId, Integer status);
}
