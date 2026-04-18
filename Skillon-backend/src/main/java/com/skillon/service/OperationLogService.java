package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {
    void addLog(Long userId, String username, String operation, String ip, String method, String url, Integer status);
}
