
package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.Badge;
import com.skillon.entity.dto.BadgeDTO;

import java.util.List;

public interface BadgeService extends IService<Badge> {
    
    /**
     * 获取用户徽章墙（包含所有徽章，标记哪些已获得）
     */
    List<BadgeDTO> getUserBadgeWall(Long userId);
    
    /**
     * 获取用户已获得的徽章
     */
    List<BadgeDTO> getUserObtainedBadges(Long userId);
    
    /**
     * 获取所有启用的徽章
     */
    List<Badge> getAllActiveBadges();
    
    /**
     * 检测并发放徽章
     */
    void checkAndAwardBadges(Long userId);
}
