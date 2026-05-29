package com.ebm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ebm.common.result.PageResult;
import com.ebm.dto.RoleQueryDTO;
import com.ebm.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    PageResult<SysRole> pageList(RoleQueryDTO query);

    List<SysRole> listAll();

    SysRole getDetail(Long id);

    void addRole(SysRole role);

    void updateRole(SysRole role);

    void deleteRoles(List<Long> ids);

    void assignMenus(Long roleId, List<Long> menuIds);
}
