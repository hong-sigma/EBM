package com.ebm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ebm.entity.SysMenu;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface SysMenuService extends IService<SysMenu> {

    List<SysMenu> listTree(SysMenu query);

    List<SysMenu> listTreeByUser();

    SysMenu getDetail(Long id);

    void addMenu(SysMenu menu);

    void updateMenu(SysMenu menu);

    void deleteMenu(Long id);
}
