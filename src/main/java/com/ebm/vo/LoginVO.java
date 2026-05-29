package com.ebm.vo;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 登录返回信息
 */
@Data
public class LoginVO {

    private String token;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    /** 角色标识集合 */
    private Set<String> roles;

    /** 权限标识集合 */
    private Set<String> permissions;
}
