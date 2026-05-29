package com.ebm.common.util;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;

/**
 * 安全工具类
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getUserId() {
        return Convert.toLong(StpUtil.getLoginIdDefaultNull());
    }

    public static String getUsername() {
        Object username = StpUtil.getSession().get("username");
        return username != null ? username.toString() : null;
    }

    public static String getUsernameOrDefault(String defaultValue) {
        String username = getUsername();
        return username != null ? username : defaultValue;
    }

    public static boolean isLogin() {
        return StpUtil.isLogin();
    }
}
