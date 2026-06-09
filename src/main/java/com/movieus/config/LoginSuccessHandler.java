package com.movieus.config;

import com.movieus.entity.User;
import com.movieus.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 登录成功后，查询完整 User 对象并存入 session，
 * 这样模板中就能用 session.currentUser 获取用户信息
 */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;

    public LoginSuccessHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        if (user != null) {
            user.setPassword(null);  // 安全：不泄露密码到 session
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", user);
        }
        response.sendRedirect("/");
    }
}
