package com.ebm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebm.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询菜单列表
     */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /**
     * 根据角色菜单ID字符串查询菜单
     */
    List<SysMenu> selectMenusByMenuIds(@Param("menuIds") List<Long> menuIds);
}
