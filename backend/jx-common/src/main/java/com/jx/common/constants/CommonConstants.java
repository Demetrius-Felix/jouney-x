package com.jx.common.constants;

/**
 * 全局公共常量
 */
public interface CommonConstants {
    /** 普通用户 */
    int ROLE_USER = 0;
    /** 管理员 */
    int ROLE_ADMIN = 1;
    /** 网关透传用户标识请求头 */
    String HEADER_USER_ID = "X-User-Id";
    String HEADER_USERNAME = "X-Username";
    String HEADER_ROLE = "X-Role";
}
