package com.ebm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ebm.common.constant.Constants;
import com.ebm.common.exception.BusinessException;
import com.ebm.common.result.PageResult;
import com.ebm.dto.UserQueryDTO;
import com.ebm.entity.SysRole;
import com.ebm.entity.SysUser;
import com.ebm.entity.SysUserRole;
import com.ebm.mapper.SysRoleMapper;
import com.ebm.mapper.SysUserMapper;
import com.ebm.mapper.SysUserRoleMapper;
import com.ebm.service.SysUserService;
import com.ebm.vo.UserExportVO;
import com.ebm.vo.UserImportVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public PageResult<SysUser> pageList(UserQueryDTO query) {
        Page<SysUser> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername())
                .like(StrUtil.isNotBlank(query.getNickname()), SysUser::getNickname, query.getNickname())
                .like(StrUtil.isNotBlank(query.getPhone()), SysUser::getPhone, query.getPhone())
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        result.getRecords().forEach(this::fillRoleInfo);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public SysUser getDetail(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        fillRoleInfo(user);
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
        user.setRoleIds(userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList()));
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUser user) {
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(BCrypt.hashpw(
                StrUtil.isBlank(user.getPassword()) ? Constants.DEFAULT_PASSWORD : user.getPassword()));
        userMapper.insert(user);
        saveUserRoles(user.getId(), user.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUser user) {
        SysUser exist = userMapper.selectById(user.getId());
        if (exist == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        userMapper.updateById(user);
        userRoleMapper.deleteByUserId(user.getId());
        saveUserRoles(user.getId(), user.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUsers(List<Long> ids) {
        if (ids.contains(1L)) {
            throw new BusinessException("不能删除超级管理员");
        }
        userMapper.deleteBatchIds(ids);
        for (Long id : ids) {
            userRoleMapper.deleteByUserId(id);
        }
    }

    @Override
    public void resetPassword(Long id, String password) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(BCrypt.hashpw(StrUtil.isBlank(password) ? Constants.DEFAULT_PASSWORD : password));
        userMapper.updateById(user);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (id == 1L) {
            throw new BusinessException("不能禁用超级管理员");
        }
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void exportUsers(HttpServletResponse response, UserQueryDTO query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername())
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus());
        List<SysUser> users = userMapper.selectList(wrapper);
        users.forEach(this::fillRoleInfo);

        List<UserExportVO> exportList = users.stream().map(u -> {
            UserExportVO vo = new UserExportVO();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setNickname(u.getNickname());
            vo.setEmail(u.getEmail());
            vo.setPhone(u.getPhone());
            vo.setStatusText(u.getStatus() == 1 ? "正常" : "禁用");
            vo.setRoleNames(u.getRoleNames());
            if (u.getCreateTime() != null) {
                vo.setCreateTime(u.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            return vo;
        }).collect(Collectors.toList());

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("用户数据", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), UserExportVO.class).sheet("用户").doWrite(exportList);
        } catch (Exception e) {
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importUsers(MultipartFile file) {
        try {
            List<UserImportVO> list = EasyExcel.read(file.getInputStream())
                    .head(UserImportVO.class).sheet().doReadSync();
            for (UserImportVO item : list) {
                if (StrUtil.isBlank(item.getUsername())) {
                    continue;
                }
                if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, item.getUsername())) > 0) {
                    continue;
                }
                SysUser user = new SysUser();
                user.setUsername(item.getUsername());
                user.setNickname(item.getNickname());
                user.setEmail(item.getEmail());
                user.setPhone(item.getPhone());
                user.setStatus("禁用".equals(item.getStatusText()) ? 0 : 1);
                user.setPassword(BCrypt.hashpw(Constants.DEFAULT_PASSWORD));
                userMapper.insert(user);
            }
        } catch (Exception e) {
            throw new BusinessException("导入失败: " + e.getMessage());
        }
    }

    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }

    private void fillRoleInfo(SysUser user) {
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (CollUtil.isEmpty(userRoles)) {
            return;
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
        user.setRoleNames(roles.stream().map(SysRole::getRoleName).collect(Collectors.joining(",")));
    }
}
