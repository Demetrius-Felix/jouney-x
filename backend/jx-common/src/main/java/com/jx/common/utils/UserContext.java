package com.jx.common.utils;

import com.jx.common.constants.CommonConstants;

/**
 * 登录用户上下文（由网关透传请求头写入，服务内直接读取）
 */
public class UserContext {
    private static final ThreadLocal<Long> USER_ID_TL = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME_TL = new ThreadLocal<>();
    private static final ThreadLocal<Integer> ROLE_TL = new ThreadLocal<>();

    public static void setUser(Long userId, String username, Integer role) {
        USER_ID_TL.set(userId);
        USERNAME_TL.set(username);
        ROLE_TL.set(role);
    }

    public static Long getUserId() {
        return USER_ID_TL.get();
    }

    public static String getUsername() {
        return USERNAME_TL.get();
    }

    public static Integer getRole() {
        return ROLE_TL.get();
    }

    public static boolean isAdmin() {
        return ROLE_TL.get() != null && ROLE_TL.get() == CommonConstants.ROLE_ADMIN;
    }

    public static void remove() {
        USER_ID_TL.remove();
        USERNAME_TL.remove();
        ROLE_TL.remove();
    }
}
