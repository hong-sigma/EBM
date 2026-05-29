package com.ebm.common.constant;

/**
 * 系统常量
 */
public final class Constants {

    private Constants() {
    }

    /** 超级管理员角色标识 */
    public static final String ADMIN_ROLE_KEY = "admin";

    /** 菜单类型：目录 */
    public static final String MENU_TYPE_DIR = "M";

    /** 菜单类型：菜单 */
    public static final String MENU_TYPE_MENU = "C";

    /** 菜单类型：按钮 */
    public static final String MENU_TYPE_BUTTON = "F";

    /** 状态：正常 */
    public static final int STATUS_NORMAL = 1;

    /** 状态：禁用 */
    public static final int STATUS_DISABLE = 0;

    /** 默认密码 */
    public static final String DEFAULT_PASSWORD = "123456";
}
