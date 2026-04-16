package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.CreditRecord;
import com.skillon.entity.UserCredit;

public interface CreditService extends IService<UserCredit> {
    UserCredit getUserCredit(Long userId);
    void addCredit(Long userId, Integer type, Integer score, String description);
    void addSkillExchangeCredit(Long userId1, Long userId2, Integer rating1, Integer rating2);
    boolean checkCreditLimit(Long userId1, Long userId2);
}
