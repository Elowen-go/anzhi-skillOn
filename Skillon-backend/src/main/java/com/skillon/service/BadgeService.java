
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
    
    /**
     * 管理端：获取所有徽章
     */
    List<BadgeDTO> getAllBadgesForAdmin();
    
    /**
     * 管理端：创建徽章
     */
    boolean createBadge(Badge badge);
    
    /**
     * 管理端：更新徽章
     */
    boolean updateBadge(Badge badge);
    
    /**
     * 管理端：删除徽章
     */
    boolean deleteBadge(Long badgeId);
    
    /**
     * 管理端：手动给用户发放徽章
     */
    boolean awardBadgeToUser(Long userId, Long badgeId);
}
