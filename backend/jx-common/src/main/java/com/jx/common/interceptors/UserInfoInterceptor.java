package com.jx.common.interceptors;

import com.jx.common.constants.CommonConstants;
import com.jx.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 解析网关透传的用户请求头，写入 UserContext
 */
public class UserInfoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userId = request.getHeader(CommonConstants.HEADER_USER_ID);
        if (userId != null && !userId.isBlank()) {
            String username = request.getHeader(CommonConstants.HEADER_USERNAME);
            String role = request.getHeader(CommonConstants.HEADER_ROLE);
            UserContext.setUser(Long.valueOf(userId), username == null ? null : username,
                    role == null || role.isBlank() ? null : Integer.valueOf(role));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.remove();
    }
}
