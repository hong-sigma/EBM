package com.ebm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebm.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户角色关联 Mapper
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    int deleteByUserId(@Param("userId") Long userId);
}
