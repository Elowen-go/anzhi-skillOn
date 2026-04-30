package com.skillon.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.OperationLog;
import com.skillon.mapper.OperationLogMapper;
import com.skillon.service.OperationLogService;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {
    
    /**
     * 添加操作日志
     * @param userId 用户ID
     * @param username 用户名
     * @param operation 操作类型
     * @param ip IP地址
     * @param method 请求方法
     * @param url 请求URL
     * @param status 状态（0-成功，1-失败）
     */
    @Override
    public void addLog(Long userId, String username, String operation, String ip, String method, String url, Integer status) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setIpAddress(ip);
        log.setRequestMethod(method);
        log.setRequestUrl(url);
        log.setStatus(status);
        save(log);
    }
}
