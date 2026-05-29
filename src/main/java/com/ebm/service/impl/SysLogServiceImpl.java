package com.ebm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ebm.common.result.PageResult;
import com.ebm.dto.LogQueryDTO;
import com.ebm.entity.SysLog;
import com.ebm.mapper.SysLogMapper;
import com.ebm.service.SysLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志服务实现
 */
@Service
@RequiredArgsConstructor
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    private final SysLogMapper logMapper;

    @Override
    public PageResult<SysLog> pageList(LogQueryDTO query) {
        Page<SysLog> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getTitle()), SysLog::getTitle, query.getTitle())
                .like(StrUtil.isNotBlank(query.getOperName()), SysLog::getOperName, query.getOperName())
                .eq(query.getStatus() != null, SysLog::getStatus, query.getStatus())
                .ge(StrUtil.isNotBlank(query.getBeginTime()), SysLog::getOperTime, query.getBeginTime())
                .le(StrUtil.isNotBlank(query.getEndTime()), SysLog::getOperTime, query.getEndTime())
                .orderByDesc(SysLog::getOperTime);
        Page<SysLog> result = logMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Async
    @Override
    public void saveLogAsync(SysLog log) {
        logMapper.insert(log);
    }

    @Override
    public void deleteLogs(List<Long> ids) {
        logMapper.deleteBatchIds(ids);
    }

    @Override
    public void cleanLogs() {
        logMapper.delete(new LambdaQueryWrapper<>());
    }
}
