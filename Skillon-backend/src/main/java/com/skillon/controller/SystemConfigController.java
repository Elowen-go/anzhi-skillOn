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

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;
    private final OperationLogService operationLogService;

    public SystemConfigController(SystemConfigService systemConfigService, OperationLogService operationLogService) {
        this.systemConfigService = systemConfigService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/basic")
    public Response<Map<String, String>> getBasicConfig() {
        return Response.success(systemConfigService.getBasicConfig());
    }

    @GetMapping("/email")
    public Response<Map<String, String>> getEmailConfig() {
        return Response.success(systemConfigService.getEmailConfig());
    }

    @GetMapping("/payment")
    public Response<Map<String, String>> getPaymentConfig() {
        return Response.success(systemConfigService.getPaymentConfig());
    }

    @PostMapping("/basic")
    public Response<Void> updateBasicConfig(@RequestBody Map<String, String> config, HttpServletRequest request) {
        systemConfigService.updateBasicConfig(config);
        logOperation(request, "更新基础配置", 1);
        return Response.success();
    }

    @PostMapping("/email")
    public Response<Void> updateEmailConfig(@RequestBody Map<String, String> config, HttpServletRequest request) {
        systemConfigService.updateEmailConfig(config);
        logOperation(request, "更新邮件配置", 1);
        return Response.success();
    }

    @PostMapping("/payment")
    public Response<Void> updatePaymentConfig(@RequestBody Map<String, String> config, HttpServletRequest request) {
        systemConfigService.updatePaymentConfig(config);
        logOperation(request, "更新支付配置", 1);
        return Response.success();
    }

    @GetMapping("/logs")
    public Response<Page<OperationLog>> getLogs(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Page<OperationLog> pageResult = new Page<>(page, size);
        Page<OperationLog> result = operationLogService.page(pageResult, 
            new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getCreateTime));
        return Response.success(result);
    }

    @GetMapping("/info")
    public Response<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("systemName", systemConfigService.getConfigValue("systemName") != null ? systemConfigService.getConfigValue("systemName") : "SkillOn");
        info.put("version", "1.0.0");
        info.put("environment", "production");
        info.put("serverAddress", systemConfigService.getConfigValue("serverAddress") != null ? systemConfigService.getConfigValue("serverAddress") : "http://localhost:8080");
        info.put("databaseStatus", "online");
        info.put("cacheStatus", "online");
        info.put("status", "running");
        return Response.success(info);
    }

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
