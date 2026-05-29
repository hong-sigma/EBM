package com.ebm.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 前端动态路由 VO
 */
@Data
public class RouterVO {

    private String name;

    private String path;

    private String component;

    private String redirect;

    private Boolean hidden;

    private MetaVO meta;

    private List<RouterVO> children = new ArrayList<>();
}
