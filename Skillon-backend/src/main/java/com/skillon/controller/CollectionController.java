package com.skillon.controller;

import com.skillon.entity.Response;
import com.skillon.entity.UserCollection;
import com.skillon.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收藏控制器
 */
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
    public Response<Boolean> addCollection(@RequestParam Long userId, @RequestParam Long serviceId) {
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
    public Response<Boolean> removeCollection(@RequestParam Long userId, @RequestParam Long serviceId) {
        boolean result = collectionService.removeCollection(userId, serviceId);
        return Response.success(result);
    }


    /**
     * 获取用户收藏的服务列表
     * @param userId 用户ID
     * @return 收藏实体列表或错误信息
     */
    @GetMapping("/user/{userId}")
    public Response<List<UserCollection>> getByUserId(@PathVariable Long userId) {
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
    public Response<Boolean> checkCollection(@RequestParam Long userId, @RequestParam Long serviceId) {
        boolean isCollected = collectionService.isCollected(userId, serviceId);
        return Response.success(isCollected);
    }
}
