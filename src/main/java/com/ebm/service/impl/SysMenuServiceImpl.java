package com.ebm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ebm.common.exception.BusinessException;
import com.ebm.common.util.MenuTreeUtils;
import com.ebm.common.util.SecurityUtils;
import com.ebm.entity.SysMenu;
import com.ebm.mapper.SysMenuMapper;
import com.ebm.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜单服务实现
 */
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysMenuMapper menuMapper;

    @Override
    public List<SysMenu> listTree(SysMenu query) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StrUtil.isNotBlank(query.getMenuName()), SysMenu::getMenuName, query.getMenuName())
                    .eq(StrUtil.isNotBlank(query.getMenuType()), SysMenu::getMenuType, query.getMenuType())
                    .eq(query.getStatus() != null, SysMenu::getStatus, query.getStatus());
        }
        wrapper.orderByAsc(SysMenu::getParentId, SysMenu::getSort);
        List<SysMenu> menus = menuMapper.selectList(wrapper);
        return MenuTreeUtils.buildTree(menus);
    }

    @Override
    public List<SysMenu> listTreeByUser() {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);
        if (menus.isEmpty()) {
            menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .orderByAsc(SysMenu::getParentId, SysMenu::getSort));
        }
        return MenuTreeUtils.buildTree(menus);
    }

    @Override
    public SysMenu getDetail(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }
        return menu;
    }

    @Override
    public void addMenu(SysMenu menu) {
        menuMapper.insert(menu);
    }

    @Override
    public void updateMenu(SysMenu menu) {
        if (menu.getId().equals(menu.getParentId())) {
            throw new BusinessException("上级菜单不能选择自己");
        }
        menuMapper.updateById(menu);
    }

    @Override
    public void deleteMenu(Long id) {
        long childCount = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("存在子菜单，无法删除");
        }
        menuMapper.deleteById(id);
    }
}
