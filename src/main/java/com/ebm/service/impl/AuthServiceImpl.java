package com.ebm.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ebm.common.constant.Constants;
import com.ebm.common.exception.BusinessException;
import com.ebm.common.util.RouterUtils;
import com.ebm.common.util.SecurityUtils;
import com.ebm.dto.LoginDTO;
import com.ebm.entity.SysMenu;
import com.ebm.entity.SysUser;
import com.ebm.mapper.SysMenuMapper;
import com.ebm.mapper.SysUserMapper;
import com.ebm.service.AuthService;
import com.ebm.vo.LoginVO;
import com.ebm.vo.RouterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, loginDTO.getUsername()));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getStatus() != Constants.STATUS_NORMAL) {
            throw new BusinessException("账号已被禁用");
        }
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        StpUtil.login(user.getId());
        StpUtil.getSession().set("username", user.getUsername());

        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRoles(getRoles(user.getId()));
        vo.setPermissions(getPermissions(user.getId()));
        return vo;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public LoginVO getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRoles(getRoles(userId));
        vo.setPermissions(getPermissions(userId));
        return vo;
    }

    @Override
    public List<RouterVO> getRouters() {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);
        return RouterUtils.buildRouters(menus);
    }

    @Override
    public Set<String> getRoles(Long userId) {
        List<String> roleKeys = userMapper.selectRoleKeysByUserId(userId);
        return new HashSet<>(roleKeys);
    }

    @Override
    public Set<String> getPermissions(Long userId) {
        if (isAdmin(userId)) {
            List<SysMenu> allMenus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .isNotNull(SysMenu::getPerms)
                    .ne(SysMenu::getPerms, ""));
            return allMenus.stream().map(SysMenu::getPerms).collect(Collectors.toSet());
        }
        List<String> perms = userMapper.selectPermsByUserId(userId);
        return new HashSet<>(perms);
    }

    private boolean isAdmin(Long userId) {
        return getRoles(userId).contains(Constants.ADMIN_ROLE_KEY);
    }
}
