package com.ebm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ebm.common.result.PageResult;
import com.ebm.dto.LogQueryDTO;
import com.ebm.entity.SysLog;

import java.util.List;

/**
 * 操作日志服务接口
 */
public interface SysLogService extends IService<SysLog> {

    PageResult<SysLog> pageList(LogQueryDTO query);

    void saveLogAsync(SysLog log);

    void deleteLogs(List<Long> ids);

    void cleanLogs();
}
