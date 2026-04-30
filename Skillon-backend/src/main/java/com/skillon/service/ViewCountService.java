package com.skillon.service;

public interface ViewCountService {
    
    /**
     * 增加服务浏览次数
     * @param serviceId 服务ID
     */
    void incrementServiceViewCount(Long serviceId);
    
    /**
     * 增加技能交换浏览次数
     * @param skillExchangeId 技能交换ID
     */
    void incrementSkillExchangeViewCount(Long skillExchangeId);
    
    /**
     * 获取服务浏览次数（从Redis获取）
     * @param serviceId 服务ID
     * @return 浏览次数增量
     */
    Long getServiceViewCount(Long serviceId);
    
    /**
     * 获取技能交换浏览次数（从Redis获取）
     * @param skillExchangeId 技能交换ID
     * @return 浏览次数增量
     */
    Long getSkillExchangeViewCount(Long skillExchangeId);
    
    /**
     * 清除服务浏览次数缓存
     * @param serviceId 服务ID
     */
    void clearServiceViewCount(Long serviceId);
    
    /**
     * 清除技能交换浏览次数缓存
     * @param skillExchangeId 技能交换ID
     */
    void clearSkillExchangeViewCount(Long skillExchangeId);
}