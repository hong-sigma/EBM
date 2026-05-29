package com.ebm.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 用户导出 VO
 */
@Data
public class UserExportVO {

    @ExcelProperty("用户ID")
    @ColumnWidth(12)
    private Long id;

    @ExcelProperty("用户名")
    @ColumnWidth(15)
    private String username;

    @ExcelProperty("昵称")
    @ColumnWidth(15)
    private String nickname;

    @ExcelProperty("邮箱")
    @ColumnWidth(25)
    private String email;

    @ExcelProperty("手机号")
    @ColumnWidth(15)
    private String phone;

    @ExcelProperty("状态")
    @ColumnWidth(10)
    private String statusText;

    @ExcelProperty("角色")
    @ColumnWidth(20)
    private String roleNames;

    @ExcelProperty("创建时间")
    @ColumnWidth(20)
    private String createTime;
}
