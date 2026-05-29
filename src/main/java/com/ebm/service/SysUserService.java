package com.ebm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ebm.common.result.PageResult;
import com.ebm.dto.UserQueryDTO;
import com.ebm.entity.SysUser;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    PageResult<SysUser> pageList(UserQueryDTO query);

    SysUser getDetail(Long id);

    void addUser(SysUser user);

    void updateUser(SysUser user);

    void deleteUsers(List<Long> ids);

    void resetPassword(Long id, String password);

    void changeStatus(Long id, Integer status);

    void exportUsers(HttpServletResponse response, UserQueryDTO query);

    void importUsers(MultipartFile file);
}
