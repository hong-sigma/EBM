package com.ebm;

import cn.hutool.crypto.digest.BCrypt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHashTest {

    @Test
    void verifyAdminPassword() {
        String hash = "$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2";
        assertTrue(BCrypt.checkpw("admin123", hash), "默认密码 admin123 校验失败，请更新 sql/init.sql 中的 password 字段");
        System.out.println("新密码哈希(备用): " + BCrypt.hashpw("admin123"));
    }
}
