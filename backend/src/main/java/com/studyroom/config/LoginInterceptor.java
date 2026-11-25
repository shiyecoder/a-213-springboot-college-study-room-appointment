package com.studyroom.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyroom.common.Constants;
import com.studyroom.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器
 * 用于验证用户是否已登录，未登录的请求将被拦截并返回未登录提示
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /** JSON序列化工具 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 请求预处理方法
     * 在Controller方法执行之前进行拦截，检查用户是否已登录
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器
     * @return true-放行请求，false-拦截请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        /* OPTIONS预检请求直接放行，支持CORS跨域 */
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        /* 从Session中获取用户ID，判断是否已登录 */
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(Constants.SESSION_USER_ID) != null) {
            return true;
        }

        /* 未登录，返回401未授权响应 */
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        Result<Object> result = Result.error(401, "未登录或登录已过期，请重新登录");
        response.getWriter().write(objectMapper.writeValueAsString(result));
        return false;
    }
}
