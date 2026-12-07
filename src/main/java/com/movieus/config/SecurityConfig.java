package com.movieus.config;

import com.movieus.entity.User;
import com.movieus.service.UserService;
import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UserService users) {
        return username -> {
            User user = users.findByUsername(username);
            if (user == null) throw new UsernameNotFoundException("用户不存在: " + username);
            return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), List.of());
        };
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, UserService users) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.requestMatchers("/", "/index", "/search", "/css/**", "/js/**",
                "/images/**", "/uploads/**", "/movie/**", "/soundtrack/**", "/admin/**", "/user/register").permitAll()
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/user/login").loginProcessingUrl("/user/doLogin")
                .successHandler((request, response, authentication) -> {
                    User user = users.findByUsername(authentication.getName());
                    if (user != null) {
                        user.setPassword(null);
                        request.getSession().setAttribute("currentUser", user);
                    }
                    response.sendRedirect("/");
                }).permitAll())
            .logout(logout -> logout.logoutUrl("/user/logout").logoutSuccessUrl("/").permitAll())
            .csrf(csrf -> csrf.disable()).build();
    }
}
