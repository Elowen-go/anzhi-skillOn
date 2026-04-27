package com.skillon.service;

import com.skillon.entity.dto.SkillExchangeMatchDTO;

import java.util.List;

public interface SkillExchangeMatchService {

    List<SkillExchangeMatchDTO> findMatchesForUser(Long userId, int limit);

    List<SkillExchangeMatchDTO> findMatchesForSkillExchange(Long skillExchangeId, int limit);
}
