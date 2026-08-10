package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.UserCollection;
import com.skillon.service.CollectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.skillon.entity.User;

import java.util.List;

/**
 * 收藏控制器
 */
@Slf4j
@RestController
@RequestMapping("/collections")
public class CollectionController {

    @Autowired
    private CollectionService collectionService;

    /**
     * 添加收藏
     * @param userId 用户ID
     * @param serviceId 服务ID
     * @return 是否添加成功或错误信息
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> addCollection(@RequestParam Long userId, @RequestParam Long serviceId,
                                           @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || !currentUser.getId().equals(userId)) return Response.error(403, "无权操作该用户收藏");
        boolean result = collectionService.addCollection(userId, serviceId);
        return Response.success(result);
    }


    /**
     * 删除收藏
     * @param userId 用户ID
     * @param serviceId 服务ID
     * @return 是否删除成功或错误信息
     */
    @DeleteMapping
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> removeCollection(@RequestParam Long userId, @RequestParam Long serviceId,
                                              @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || !currentUser.getId().equals(userId)) return Response.error(403, "无权操作该用户收藏");
        boolean result = collectionService.removeCollection(userId, serviceId);
        return Response.success(result);
    }


    /**
     * 获取用户收藏的服务列表
     * @param userId 用户ID
     * @return 收藏实体列表或错误信息
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<UserCollection>> getByUserId(@PathVariable Long userId,
                                                      @AuthenticationPrincipal User currentUser) {
        if (currentUser == null || !userId.equals(currentUser.getId())) return Response.error(403, "无权查看该用户收藏");
        List<UserCollection> collections = collectionService.getByUserId(userId);
        return Response.success(collections);
    }


    /**
     * 检查用户是否收藏了服务
     * @param userId 用户ID
     * @param serviceId 服务ID
     * @return 是否收藏或错误信息
     */
    @GetMapping("/check")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> checkCollection(@RequestParam Long userId, @RequestParam Long serviceId,
                                             @AuthenticationPrincipal User currentUser) {
        try {
            if (currentUser == null || !currentUser.getId().equals(userId)) return Response.error(403, "无权查看该用户收藏");
            boolean isCollected = collectionService.isCollected(userId, serviceId);
            return Response.success(isCollected);
        } catch (Exception e) {
            log.error("收藏检查失败 userId={} serviceId={}: ", userId, serviceId, e);
            return Response.error(500, "收藏检查失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
