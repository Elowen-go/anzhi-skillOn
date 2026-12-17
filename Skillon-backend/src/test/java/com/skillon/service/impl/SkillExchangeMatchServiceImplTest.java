package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.dto.SkillExchangeMatchDTO;
import com.skillon.service.CategoryService;
import com.skillon.service.SkillExchangeService;
import com.skillon.service.UserService;
import com.skillon.utils.TextSimilarityUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkillExchangeMatchServiceImplTest {

    @Mock
    private SkillExchangeService skillExchangeService;

    @Mock
    private UserService userService;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private SkillExchangeMatchServiceImpl matchService;

    @Test
    void returnsComplementarySkillWithSourceContext() {
        SkillExchange source = skill(1L, 10L, "我的摄影交换", "摄影", "英语", "成都");
        SkillExchange candidate = skill(2L, 20L, "英语换摄影", "英语", "摄影", "成都");

        when(skillExchangeService.list(any(QueryWrapper.class)))
                .thenReturn(List.of(source), List.of(candidate));
        when(skillExchangeService.getById(1L)).thenReturn(source);

        List<SkillExchangeMatchDTO> result = matchService.findMatchesForUser(10L, 10);

        assertFalse(result.isEmpty());
        SkillExchangeMatchDTO match = result.getFirst();
        assertEquals(2L, match.getSkillExchange().getId());
        assertEquals(1L, match.getSourceSkillExchangeId());
        assertEquals("我的摄影交换", match.getSourceSkillTitle());
        assertTrue(match.getMatchScore() > 0.1);
    }

    @Test
    void returnsMultipleMatchingSkillsFromSamePartner() {
        SkillExchange source = skill(1L, 10L, "摄影交换", "摄影", "英语", "成都");
        SkillExchange best = skill(2L, 20L, "英语交流", "英语", "摄影", "成都");
        SkillExchange anotherMatch = skill(3L, 20L, "英语口语与摄影构图", "英语口语", "摄影构图", "成都");

        when(skillExchangeService.list(any(QueryWrapper.class)))
                .thenReturn(List.of(source), List.of(best, anotherMatch));
        when(skillExchangeService.getById(1L)).thenReturn(source);

        List<SkillExchangeMatchDTO> result = matchService.findMatchesForUser(10L, 10);

        assertEquals(2, result.size());
        assertEquals(2L, result.getFirst().getSkillExchange().getId());
        assertEquals(20L, result.get(1).getSkillExchange().getUserId());
        assertEquals(3L, result.get(1).getSkillExchange().getId());
    }

    @Test
    void chineseSkillPhrasesAndCommaSeparatedTagsAreCompared() {
        assertTrue(TextSimilarityUtil.calculateCosineSimilarity("想学习英语口语", "英语口语交流") > 0.2);
        assertEquals(1.0, TextSimilarityUtil.calculateJaccardSimilarity("摄影,英语", "英语，摄影"));
        assertEquals(0.0, TextSimilarityUtil.calculateCosineSimilarity("摄影", "园艺"));
    }

    private SkillExchange skill(Long id, Long userId, String title, String iCan, String iWant, String city) {
        SkillExchange skill = new SkillExchange();
        skill.setId(id);
        skill.setUserId(userId);
        skill.setTitle(title);
        skill.setICan(iCan);
        skill.setIWant(iWant);
        skill.setCity(city);
        skill.setCategoryId(1L);
        skill.setTags("交流,学习");
        skill.setStatus(1);
        return skill;
    }
}
