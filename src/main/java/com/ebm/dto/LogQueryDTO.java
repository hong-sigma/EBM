package com.ebm.dto;

import lombok.Data;

/**
 * 日志查询参数
 */
@Data
public class LogQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String title;

    private String operName;

    private Integer status;

    private String beginTime;

    private String endTime;
}
