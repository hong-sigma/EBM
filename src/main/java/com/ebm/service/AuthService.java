package com.ebm.service;

import com.ebm.dto.LoginDTO;
import com.ebm.vo.LoginVO;
import com.ebm.vo.RouterVO;

import java.util.List;
import java.util.Set;

/**
 * 认证服务接口
 */
public interface AuthService {

    LoginVO login(LoginDTO loginDTO);

    void logout();

    LoginVO getUserInfo();

    List<RouterVO> getRouters();

    Set<String> getRoles(Long userId);

    Set<String> getPermissions(Long userId);
}
