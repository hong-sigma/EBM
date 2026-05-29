package com.ebm.vo;

import lombok.Data;

/**
 * 路由元信息
 */
@Data
public class MetaVO {

    private String title;

    private String icon;

    private Boolean noCache;

    private String link;
}
