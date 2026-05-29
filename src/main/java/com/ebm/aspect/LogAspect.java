package com.ebm.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ebm.common.annotation.Log;
import com.ebm.common.util.SecurityUtils;
import com.ebm.entity.SysLog;
import com.ebm.service.SysLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final SysLogService sysLogService;

    @Around("@annotation(controllerLog)")
    public Object around(ProceedingJoinPoint joinPoint, Log controllerLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        SysLog operLog = new SysLog();
        operLog.setTitle(controllerLog.title());
        operLog.setBusinessType(controllerLog.businessType());
        operLog.setOperTime(LocalDateTime.now());
        operLog.setOperatorType(1);
        operLog.setOperName(SecurityUtils.getUsernameOrDefault("anonymous"));

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        operLog.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName());

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operLog.setRequestMethod(request.getMethod());
            operLog.setOperUrl(request.getRequestURI());
            operLog.setOperIp(request.getRemoteAddr());
        }

        Object[] args = joinPoint.getArgs();
        try {
            String params = JSONUtil.toJsonStr(args);
            operLog.setOperParam(StrUtil.sub(params, 0, 2000));
        } catch (Exception ignored) {
            operLog.setOperParam("");
        }

        Object result;
        try {
            result = joinPoint.proceed();
            operLog.setStatus(1);
            try {
                operLog.setJsonResult(StrUtil.sub(JSONUtil.toJsonStr(result), 0, 2000));
            } catch (Exception ignored) {
                operLog.setJsonResult("");
            }
        } catch (Throwable e) {
            operLog.setStatus(0);
            operLog.setErrorMsg(StrUtil.sub(e.getMessage(), 0, 2000));
            throw e;
        } finally {
            operLog.setCostTime(System.currentTimeMillis() - startTime);
            sysLogService.saveLogAsync(operLog);
        }
        return result;
    }
}
