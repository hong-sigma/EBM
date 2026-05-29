package com.ebm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ebm.common.exception.BusinessException;
import com.ebm.common.result.PageResult;
import com.ebm.dto.RoleQueryDTO;
import com.ebm.entity.SysRole;
import com.ebm.mapper.SysRoleMapper;
import com.ebm.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMapper roleMapper;

    @Override
    public PageResult<SysRole> pageList(RoleQueryDTO query) {
        Page<SysRole> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getRoleName()), SysRole::getRoleName, query.getRoleName())
                .like(StrUtil.isNotBlank(query.getRoleKey()), SysRole::getRoleKey, query.getRoleKey())
                .eq(query.getStatus() != null, SysRole::getStatus, query.getStatus())
                .orderByAsc(SysRole::getSort);
        Page<SysRole> result = roleMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public List<SysRole> listAll() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort));
    }

    @Override
    public SysRole getDetail(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        if (StrUtil.isNotBlank(role.getMenuIds())) {
            role.setMenuIdList(Arrays.stream(role.getMenuIds().split(","))
                    .map(Long::parseLong).collect(Collectors.toList()));
        }
        return role;
    }

    @Override
    public void addRole(SysRole role) {
        if (roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleKey, role.getRoleKey())) > 0) {
            throw new BusinessException("角色标识已存在");
        }
        role.setMenuIds(buildMenuIds(role.getMenuIdList()));
        roleMapper.insert(role);
    }

    @Override
    public void updateRole(SysRole role) {
        if ("admin".equals(role.getRoleKey()) && role.getId() != null && role.getId() != 1L) {
            throw new BusinessException("admin 角色标识不可被其他角色使用");
        }
        role.setMenuIds(buildMenuIds(role.getMenuIdList()));
        roleMapper.updateById(role);
    }

    @Override
    public void deleteRoles(List<Long> ids) {
        if (ids.contains(1L)) {
            throw new BusinessException("不能删除超级管理员角色");
        }
        roleMapper.deleteBatchIds(ids);
    }

    @Override
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = new SysRole();
        role.setId(roleId);
        role.setMenuIds(buildMenuIds(menuIds));
        roleMapper.updateById(role);
    }

    private String buildMenuIds(List<Long> menuIds) {
        if (CollUtil.isEmpty(menuIds)) {
            return null;
        }
        return menuIds.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
