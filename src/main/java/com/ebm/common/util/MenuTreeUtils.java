package com.ebm.common.util;

import com.ebm.entity.SysMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单树构建工具
 */
public final class MenuTreeUtils {

    private MenuTreeUtils() {
    }

    public static List<SysMenu> buildTree(List<SysMenu> menus) {
        List<SysMenu> tree = new ArrayList<>();
        List<Long> ids = menus.stream().map(SysMenu::getId).collect(Collectors.toList());
        for (SysMenu menu : menus) {
            if (!ids.contains(menu.getParentId())) {
                tree.add(findChildren(menu, menus));
            }
        }
        if (tree.isEmpty()) {
            return menus;
        }
        return tree;
    }

    private static SysMenu findChildren(SysMenu parent, List<SysMenu> menus) {
        List<SysMenu> children = menus.stream()
                .filter(m -> parent.getId().equals(m.getParentId()))
                .map(m -> findChildren(m, menus))
                .collect(Collectors.toList());
        parent.setChildren(children);
        return parent;
    }
}
