package com.ebm.dto;

import lombok.Data;

/**
 * 角色查询参数
 */
@Data
public class RoleQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String roleName;

    private String roleKey;

    private Integer status;
}
