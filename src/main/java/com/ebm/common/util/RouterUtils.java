package com.ebm.common.util;

import cn.hutool.core.util.StrUtil;
import com.ebm.common.constant.Constants;
import com.ebm.entity.SysMenu;
import com.ebm.vo.MetaVO;
import com.ebm.vo.RouterVO;

import java.util.ArrayList;
import java.util.List;

/**
 * 前端动态路由构建工具
 */
public final class RouterUtils {

    private RouterUtils() {
    }

    public static List<RouterVO> buildRouters(List<SysMenu> flatMenus) {
        List<SysMenu> tree = MenuTreeUtils.buildTree(flatMenus);
        List<RouterVO> routers = new ArrayList<>();
        for (SysMenu menu : tree) {
            if (Constants.MENU_TYPE_DIR.equals(menu.getMenuType())
                    || Constants.MENU_TYPE_MENU.equals(menu.getMenuType())) {
                routers.add(buildRouterFromTree(menu));
            }
        }
        return routers;
    }

    private static RouterVO buildRouterFromTree(SysMenu menu) {
        RouterVO router = new RouterVO();
        router.setHidden(menu.getVisible() != null && menu.getVisible() == 0);
        router.setName(getRouteName(menu));
        router.setPath(getRouterPath(menu));
        router.setComponent(getComponent(menu));
        router.setMeta(buildMeta(menu));
        if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
            List<RouterVO> childRouters = new ArrayList<>();
            for (SysMenu child : menu.getChildren()) {
                if (Constants.MENU_TYPE_DIR.equals(child.getMenuType())
                        || Constants.MENU_TYPE_MENU.equals(child.getMenuType())) {
                    childRouters.add(buildRouterFromTree(child));
                }
            }
            router.setChildren(childRouters);
            if (Constants.MENU_TYPE_DIR.equals(menu.getMenuType()) && !childRouters.isEmpty()) {
                router.setRedirect(childRouters.get(0).getPath());
            }
        }
        return router;
    }

    private static RouterVO buildRouter(SysMenu menu, List<SysMenu> allMenus) {
        RouterVO router = new RouterVO();
        router.setHidden(menu.getVisible() != null && menu.getVisible() == 0);
        router.setName(getRouteName(menu));
        router.setPath(getRouterPath(menu));
        router.setComponent(getComponent(menu));
        router.setMeta(buildMeta(menu));

        List<SysMenu> children = allMenus.stream()
                .filter(m -> menu.getId().equals(m.getParentId()))
                .toList();

        if (!children.isEmpty()) {
            List<RouterVO> childRouters = new ArrayList<>();
            for (SysMenu child : children) {
                if (Constants.MENU_TYPE_DIR.equals(child.getMenuType())
                        || Constants.MENU_TYPE_MENU.equals(child.getMenuType())) {
                    childRouters.add(buildRouter(child, allMenus));
                }
            }
            router.setChildren(childRouters);
            if (Constants.MENU_TYPE_DIR.equals(menu.getMenuType()) && !childRouters.isEmpty()) {
                router.setRedirect(childRouters.get(0).getPath());
            }
        }
        return router;
    }

    private static String getRouteName(SysMenu menu) {
        return StrUtil.upperFirst(menu.getPath());
    }

    private static String getRouterPath(SysMenu menu) {
        if (menu.getParentId() == 0) {
            return "/" + menu.getPath().replaceFirst("^/", "");
        }
        return menu.getPath();
    }

    private static String getComponent(SysMenu menu) {
        if (Constants.MENU_TYPE_DIR.equals(menu.getMenuType())) {
            return "Layout";
        }
        return menu.getComponent();
    }

    private static MetaVO buildMeta(SysMenu menu) {
        MetaVO meta = new MetaVO();
        meta.setTitle(menu.getMenuName());
        meta.setIcon(menu.getIcon());
        meta.setNoCache(false);
        return meta;
    }
}
