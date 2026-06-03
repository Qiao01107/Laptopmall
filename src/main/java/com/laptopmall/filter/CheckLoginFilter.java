
package com.laptopmall.filter;

import com.laptopmall.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@Order(1)
public class CheckLoginFilter implements Filter {

    private static final List<String> ALLOWED_PATHS = Arrays.asList(
            "/login", "/register",
            "/js/jquery-3.3.1.min.js", "/js/bootstrap.min.js",
            "/css/bootstrap.css", "/css/bootstrap.min.css",
            "/css/pricing.css", "/images/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession();
        String path = req.getServletPath();
        
        System.out.println("Request path: " + path);
        
        boolean allowed = ALLOWED_PATHS.stream().anyMatch(path::startsWith);
        User user = (User) session.getAttribute("CURRENT_USER");
        
        if (!allowed && user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        
        chain.doFilter(request, response);
    }
}
