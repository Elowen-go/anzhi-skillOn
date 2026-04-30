
package com.skillon.controller;

import com.skillon.annotation.RateLimit;
import com.skillon.entity.Badge;
import com.skillon.entity.Response;
import com.skillon.entity.dto.BadgeDTO;
import com.skillon.service.BadgeService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping({"/api/badge", "/badge"})
@CrossOrigin(origins = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class BadgeController {

    @Resource
    private BadgeService badgeService;

    /**
     * 获取用户徽章墙（包含所有徽章，标记哪些已获得）
     */
    @GetMapping("/wall/{userId}")
    @RateLimit(window = 60, limit = 30)
    public Response<List<BadgeDTO>> getUserBadgeWall(@PathVariable Long userId) {
        List<BadgeDTO> badges = badgeService.getUserBadgeWall(userId);
        return Response.success(badges);
    }

    /**
     * 获取用户已获得的徽章
     */
    @GetMapping("/user/{userId}")
    @RateLimit(window = 60, limit = 30)
    public Response<List<BadgeDTO>> getUserObtainedBadges(@PathVariable Long userId) {
        List<BadgeDTO> badges = badgeService.getUserObtainedBadges(userId);
        return Response.success(badges);
    }

    /**
     * 手动检测并发放徽章（调试用）
     */
    @PostMapping("/check/{userId}")
    public Response<Void> checkBadges(@PathVariable Long userId) {
        badgeService.checkAndAwardBadges(userId);
        return Response.success(null);
    }

    /**
     * 管理端：获取所有徽章
     */
    @GetMapping("/admin/all")
    public Response<List<Badge>> getAllBadges() {
        return Response.success(badgeService.getAllBadges());
    }

    /**
     * 管理端：创建徽章
     */
    @PostMapping("/admin/create")
    public Response<Void> createBadge(@RequestBody Badge badge) {
        boolean success = badgeService.createBadge(badge);
        return success ? Response.success(null) : Response.error("创建失败");
    }

    /**
     * 管理端：更新徽章
     */
    @PutMapping("/admin/update")
    public Response<Void> updateBadge(@RequestBody Badge badge) {
        boolean success = badgeService.updateBadge(badge);
        return success ? Response.success(null) : Response.error("更新失败");
    }

    /**
     * 管理端：删除徽章
     */
    @DeleteMapping("/admin/delete/{badgeId}")
    public Response<Void> deleteBadge(@PathVariable Long badgeId) {
        boolean success = badgeService.deleteBadge(badgeId);
        return success ? Response.success(null) : Response.error("删除失败");
    }

    /**
     * 管理端：手动给用户发放徽章
     */
    @PostMapping("/admin/award")
    public Response<Void> awardBadgeToUser(@RequestParam Long userId, @RequestParam Long badgeId) {
        boolean success = badgeService.awardBadgeToUser(userId, badgeId);
        return success ? Response.success(null) : Response.error("发放失败（可能已经获得过）");
    }
}

