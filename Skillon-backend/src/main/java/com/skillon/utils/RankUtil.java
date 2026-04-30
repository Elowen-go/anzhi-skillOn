package com.skillon.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class RankUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String SERVICE_RANK_KEY = "rank:service";
    private static final String SKILL_EXCHANGE_RANK_KEY = "rank:skill_exchange";

    /**
     * 增加服务的浏览次数（更新排行）
     */
    public void incrementServiceView(Long serviceId) {
        redisTemplate.opsForZSet().incrementScore(SERVICE_RANK_KEY, String.valueOf(serviceId), 1);
    }

    /**
     * 增加技能交换的浏览次数（更新排行）
     */
    public void incrementSkillExchangeView(Long skillExchangeId) {
        redisTemplate.opsForZSet().incrementScore(SKILL_EXCHANGE_RANK_KEY, String.valueOf(skillExchangeId), 1);
    }

    /**
     * 获取热门服务TOP N
     */
    public List<Long> getHotServiceIds(int topN) {
        Set<ZSetOperations.TypedTuple<Object>> tuples = redisTemplate.opsForZSet().reverseRangeWithScores(SERVICE_RANK_KEY, 0, topN - 1);
        List<Long> ids = new ArrayList<>();
        if (tuples != null) {
            for (ZSetOperations.TypedTuple<Object> tuple : tuples) {
                ids.add(Long.valueOf((String) tuple.getValue()));
            }
        }
        return ids;
    }

    /**
     * 获取热门技能交换TOP N
     */
    public List<Long> getHotSkillExchangeIds(int topN) {
        Set<ZSetOperations.TypedTuple<Object>> tuples = redisTemplate.opsForZSet().reverseRangeWithScores(SKILL_EXCHANGE_RANK_KEY, 0, topN - 1);
        List<Long> ids = new ArrayList<>();
        if (tuples != null) {
            for (ZSetOperations.TypedTuple<Object> tuple : tuples) {
                ids.add(Long.valueOf((String) tuple.getValue()));
            }
        }
        return ids;
    }
}
