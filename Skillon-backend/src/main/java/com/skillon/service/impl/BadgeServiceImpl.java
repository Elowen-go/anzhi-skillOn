
package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.Badge;
import com.skillon.entity.User;
import com.skillon.entity.UserBadge;
import com.skillon.entity.dto.BadgeDTO;
import com.skillon.mapper.BadgeMapper;
import com.skillon.mapper.UserBadgeMapper;
import com.skillon.mapper.UserMapper;
import com.skillon.service.BadgeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BadgeServiceImpl extends ServiceImpl<BadgeMapper, Badge> implements BadgeService {

    @Value("${file.upload.url}")
    private String fileBaseUrl;

    @Resource // 注入用户徽章Mapper
    private UserBadgeMapper userBadgeMapper;
    
    @Resource // 注入用户Mapper
    private UserMapper userMapper;

    /**
     * 获取用户徽章墙（包含已获得和未获得的徽章）
     * @param userId 用户ID
     * @return 用户徽章墙DTO列表
     */
    @Override
    public List<BadgeDTO> getUserBadgeWall(Long userId) {
        // 1. 获取所有启用的徽章
        List<Badge> allBadges = getAllActiveBadges();
        
        // 2. 获取用户已获得的徽章
        LambdaQueryWrapper<UserBadge> userBadgeWrapper = new LambdaQueryWrapper<>();
        userBadgeWrapper.eq(UserBadge::getUserId, userId);
        List<UserBadge> userBadges = userBadgeMapper.selectList(userBadgeWrapper);
        
        // 3. 转换为 map 方便查找
        Map<Long, UserBadge> userBadgeMap = userBadges.stream()
                .collect(Collectors.toMap(UserBadge::getBadgeId, ub -> ub));
        
        // 4. 组装返回数据
        List<BadgeDTO> result = new ArrayList<>();
        for (Badge badge : allBadges) {
            BadgeDTO dto = new BadgeDTO();
            BeanUtils.copyProperties(badge, dto);
            
            // 统一处理徽章图片地址，兼容历史数据中的文件名和 badges/文件名格式
            dto.setIconActive(toBadgeImageUrl(dto.getIconActive()));
            dto.setIconInactive(toBadgeImageUrl(dto.getIconInactive()));
            
            // 判断是否已获得
            if (userBadgeMap.containsKey(badge.getId())) {
                dto.setObtained(true);
                dto.setObtainTime(userBadgeMap.get(badge.getId()).getObtainTime());
            } else {
                dto.setObtained(false);
            }
            
            result.add(dto);
        }
        
        return result;
    }

    /**
     * 获取用户已获得的徽章（管理员用）
     * @param userId 用户ID
     * @return 用户已获得的徽章DTO列表
     */
    @Override
    public List<BadgeDTO> getUserObtainedBadges(Long userId) {
        List<BadgeDTO> result = new ArrayList<>();
        
        LambdaQueryWrapper<UserBadge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBadge::getUserId, userId);
        List<UserBadge> userBadges = userBadgeMapper.selectList(wrapper);
        
        for (UserBadge userBadge : userBadges) {
            Badge badge = getById(userBadge.getBadgeId());
            if (badge != null && badge.getIsActive() == 1) {
                BadgeDTO dto = new BadgeDTO();
                BeanUtils.copyProperties(badge, dto);
                
                dto.setIconActive(toBadgeImageUrl(dto.getIconActive()));
                dto.setIconInactive(toBadgeImageUrl(dto.getIconInactive()));
                
                dto.setObtained(true);
                dto.setObtainTime(userBadge.getObtainTime());
                result.add(dto);
            }
        }
        
        return result;
    }

    /**
     * 获取所有启用的徽章
     * @return 所有启用的徽章列表
     */
    @Override
    public List<Badge> getAllActiveBadges() {
        LambdaQueryWrapper<Badge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Badge::getIsActive, 1);
        wrapper.orderByAsc(Badge::getSort);
        return list(wrapper);
    }

    /**
     * 检查并奖励徽章
     * @param userId 用户ID
     */
    @Override
    public void checkAndAwardBadges(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        
        List<Badge> allBadges = getAllActiveBadges();
        List<BadgeDTO> userCurrentBadges = getUserObtainedBadges(userId);
        List<Long> userBadgeIds = userCurrentBadges.stream()
                .map(BadgeDTO::getId)
                .collect(Collectors.toList());
        
        for (Badge badge : allBadges) {
            if (userBadgeIds.contains(badge.getId())) {
                continue;
            }
            
            boolean shouldAward = false;
            
            if ("credit".equals(badge.getConditionType())) {
                if (user.getCreditScore() != null && user.getCreditScore() >= badge.getConditionValue()) {
                    shouldAward = true;
                }
            }
            
            if (shouldAward) {
                UserBadge userBadge = new UserBadge();
                userBadge.setUserId(userId);
                userBadge.setBadgeId(badge.getId());
                userBadge.setIsNew(1);
                userBadge.setObtainTime(LocalDateTime.now());
                userBadge.setCreateTime(LocalDateTime.now());
                userBadge.setUpdateTime(LocalDateTime.now());
                userBadgeMapper.insert(userBadge);
            }
        }
    }

    /**
     * 获取所有徽章（管理员用）
     * @return 所有徽章DTO列表
     */
    @Override
    public List<BadgeDTO> getAllBadgesForAdmin() {
        List<Badge> allBadges = this.list();
        List<BadgeDTO> result = new ArrayList<>();
        
        for (Badge badge : allBadges) {
            BadgeDTO dto = new BadgeDTO();
            BeanUtils.copyProperties(badge, dto);
            
            dto.setIconActive(toBadgeImageUrl(dto.getIconActive()));
            dto.setIconInactive(toBadgeImageUrl(dto.getIconInactive()));
            
            result.add(dto);
        }
        
        return result;
    }

    /**
     * 创建徽章
     * @param badge 徽章对象
     * @return 是否创建成功
     */
    @Override
    public boolean createBadge(Badge badge) {
        badge.setCreateTime(LocalDateTime.now());
        badge.setUpdateTime(LocalDateTime.now());
        return this.save(badge);
    }

    private String toBadgeImageUrl(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return imagePath;
        }
        String normalized = imagePath.trim().replace('\\', '/');
        if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
            return normalized;
        }
        if (normalized.startsWith("/api/files/")) {
            return joinFileBaseUrl(normalized.substring("/api/files/".length()));
        }
        if (normalized.startsWith("/files/")) {
            return joinFileBaseUrl(normalized.substring("/files/".length()));
        }
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.startsWith("api/files/")) {
            normalized = normalized.substring("api/files/".length());
        } else if (normalized.startsWith("files/")) {
            normalized = normalized.substring("files/".length());
        }
        if (normalized.startsWith("badges/")) {
            normalized = normalized.substring("badges/".length());
        }
        return joinFileBaseUrl("badges/" + normalized);
    }

    private String joinFileBaseUrl(String relativePath) {
        String baseUrl = fileBaseUrl.endsWith("/")
                ? fileBaseUrl.substring(0, fileBaseUrl.length() - 1)
                : fileBaseUrl;
        return baseUrl + "/" + relativePath.replaceFirst("^/+", "");
    }

    @Override
    public boolean updateBadge(Badge badge) {
        badge.setUpdateTime(LocalDateTime.now());
        return this.updateById(badge);
    }

    @Override
    public boolean deleteBadge(Long badgeId) {
        // 先删除用户获得的徽章记录
        LambdaQueryWrapper<UserBadge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBadge::getBadgeId, badgeId);
        userBadgeMapper.delete(wrapper);
        
        // 再删除徽章
        return this.removeById(badgeId);
    }

    @Override
    public boolean awardBadgeToUser(Long userId, Long badgeId) {
        // 检查用户是否已经获得这个徽章
        LambdaQueryWrapper<UserBadge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBadge::getUserId, userId).eq(UserBadge::getBadgeId, badgeId);
        UserBadge existing = userBadgeMapper.selectOne(wrapper);
        if (existing != null) {
            return false; // 已经获得过了
        }
        
        // 发放徽章
        UserBadge userBadge = new UserBadge();
        userBadge.setUserId(userId);
        userBadge.setBadgeId(badgeId);
        userBadge.setIsNew(1);
        userBadge.setObtainTime(LocalDateTime.now());
        userBadge.setCreateTime(LocalDateTime.now());
        userBadge.setUpdateTime(LocalDateTime.now());
        return userBadgeMapper.insert(userBadge) > 0;
    }
}
