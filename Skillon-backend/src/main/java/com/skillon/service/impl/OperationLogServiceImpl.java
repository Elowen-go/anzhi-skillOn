package com.skillon.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.OperationLog;
import com.skillon.mapper.OperationLogMapper;
import com.skillon.service.OperationLogService;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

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
