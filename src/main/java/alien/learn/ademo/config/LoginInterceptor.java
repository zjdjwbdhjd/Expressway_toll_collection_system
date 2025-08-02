package alien.learn.ademo.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        
        // 登录相关路径放行
        if (uri.contains("/login") || uri.contains("/static/")) {
            return true;
        }
        
        // 检查登录状态
        HttpSession session = request.getSession();
        if (session.getAttribute("user") != null) {
            return true;
        }
        
        response.sendRedirect("/login");
        return false;
    }
} 