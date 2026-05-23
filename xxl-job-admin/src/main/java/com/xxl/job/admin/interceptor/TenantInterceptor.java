package com.xxl.job.admin.interceptor;

import com.xxl.job.admin.config.TenantContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object tenantIdObj = request.getSession().getAttribute("tenantId");
        Integer tenantId = null;
        if (tenantIdObj != null) {
            tenantId = (Integer) tenantIdObj;
        }
        if (tenantId == null) {
            tenantId = 1; // default tenantId
        }
        TenantContextHolder.setTenantId(tenantId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        TenantContextHolder.clear();
    }
}
