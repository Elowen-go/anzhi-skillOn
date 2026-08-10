package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skillon.entity.OperationLog;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.OperationLogService;
import com.skillon.service.SystemConfigService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;
    private final OperationLogService operationLogService;

    @Value("${server.port}")
    private int serverPort;

    public SystemConfigController(SystemConfigService systemConfigService, OperationLogService operationLogService) {
        this.systemConfigService = systemConfigService;
        this.operationLogService = operationLogService;
    }

    /**
     * 获取基础配置
     * @return 包含基础配置的映射
     */
    @GetMapping("/basic")
    public Response<Map<String, String>> getBasicConfig() {
        return Response.success(systemConfigService.getBasicConfig());
    }

    /**
     * 获取邮件配置
     * @return 包含邮件配置的映射
     */
    @GetMapping("/email")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Map<String, String>> getEmailConfig() {
        return Response.success(systemConfigService.getEmailConfig());
    }

    /**
     * 获取支付配置
     * @return 包含支付配置的映射
     */
    @GetMapping("/payment")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Map<String, String>> getPaymentConfig() {
        return Response.success(systemConfigService.getPaymentConfig());
    }

    /**
     * 更新基础配置
     * @param config 包含基础配置的映射
     * @return 无内容响应
     */
    @PostMapping("/basic")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Void> updateBasicConfig(@RequestBody Map<String, String> config, HttpServletRequest request) {
        systemConfigService.updateBasicConfig(config);
        logOperation(request, "更新基础配置", 1);
        return Response.success();
    }

    /**
     * 更新邮件配置
     * @param config 包含邮件配置的映射
     * @return 无内容响应
     */
    @PostMapping("/email")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Void> updateEmailConfig(@RequestBody Map<String, String> config, HttpServletRequest request) {
        systemConfigService.updateEmailConfig(config);
        logOperation(request, "更新邮件配置", 1);
        return Response.success();
    }

    /**
     * 更新支付配置
     * @param config 包含支付配置的映射
     * @return 无内容响应
     */
    @PostMapping("/payment")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Void> updatePaymentConfig(@RequestBody Map<String, String> config, HttpServletRequest request) {
        systemConfigService.updatePaymentConfig(config);
        logOperation(request, "更新支付配置", 1);
        return Response.success();
    }

    /**
     * 获取操作日志
     * @param page 页码（默认1）
     * @param size 每页数量（默认10）
     * @return 包含操作日志的分页结果
     */
    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Page<OperationLog>> getLogs(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Page<OperationLog> pageResult = new Page<>(page, size);
        Page<OperationLog> result = operationLogService.page(pageResult, 
            new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getCreateTime));
        return Response.success(result);
    }

    /**
     * 获取系统信息
     * @return 包含系统信息的映射
     */
    @GetMapping("/info")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("systemName", systemConfigService.getConfigValue("systemName") != null ? systemConfigService.getConfigValue("systemName") : "SkillOn");
        info.put("version", "1.0.0");
        info.put("environment", "production");
        info.put("serverAddress", systemConfigService.getConfigValue("serverAddress") != null
                ? systemConfigService.getConfigValue("serverAddress")
                : "http://localhost:" + serverPort);
        info.put("databaseStatus", "online");
        info.put("cacheStatus", "online");
        info.put("status", "running");
        return Response.success(info);
    }

    /**
     * 记录操作日志
     * @param request HTTP请求对象
     * @param operation 操作描述
     * @param status 操作状态（成功或失败）
     */
    private void logOperation(HttpServletRequest request, String operation, Integer status) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            String ip = request.getRemoteAddr();
            String method = request.getMethod();
            String url = request.getRequestURI();
            operationLogService.addLog(user.getId(), user.getUsername(), operation, ip, method, url, status);
        }
    }
}
