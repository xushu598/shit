package com.chuzhou.ich.interceptor;

import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理员权限拦截器：仅放行 role=admin 的请求
 */
@Component
@RequiredArgsConstructor
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        if ("admin".equals(UserContext.getRole())) {
            return true;
        }
        throw new BusinessException(403, "无权限访问");
    }
}
