package com.college.attendance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import com.college.attendance.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, LoginAttemptGuard attempts,
            CustomStudentLoginSuccessHandler studentSuccess, CustomLoginFailureHandler failure,
            CustomUserDetailsService users, PasswordEncoder encoder,
            SecurityContextRepository securityContextRepository) throws Exception {
        DaoAuthenticationProvider staffProvider = new DaoAuthenticationProvider(users);
        staffProvider.setPasswordEncoder(encoder);
        AuthenticationManager staffManager = new ProviderManager(staffProvider);
        DaoAuthenticationProvider studentProvider = new DaoAuthenticationProvider(users::loadStudentByRollNo);
        studentProvider.setPasswordEncoder(encoder);
        AuthenticationManager studentManager = new ProviderManager(studentProvider);
        DualLoginAuthenticationFilter loginFilter = new DualLoginAuthenticationFilter(
                staffManager, studentManager, failure, studentSuccess, attempts, securityContextRepository);

        http.securityContext(context -> context.securityContextRepository(securityContextRepository))
            .csrf(Customizer.withDefaults())
            .addFilterBefore((request, response, chain) -> {
                var req = (jakarta.servlet.http.HttpServletRequest) request;
                var res = (jakarta.servlet.http.HttpServletResponse) response;
                String path = req.getServletPath();
                boolean loginPost = "POST".equalsIgnoreCase(req.getMethod())
                        && ("/login".equals(path) || "/student-login".equals(path));
                String ip = req.getRemoteAddr();
                String username = req.getParameter("username");
                if (loginPost && attempts.isBlocked(ip, username)) {
                    res.sendRedirect(path + "?error=tooManyAttempts");
                    return;
                }
                if (loginPost) {
                    Integer answer = (Integer) req.getSession().getAttribute("captcha_answer");
                    try {
                        if (answer == null || Integer.parseInt(req.getParameter("answer")) != answer) {
                            attempts.recordFailure(ip, username);
                            res.sendRedirect(path + "?error=Invalid+Captcha");
                            return;
                        }
                    } catch (RuntimeException e) {
                        attempts.recordFailure(ip, username);
                        res.sendRedirect(path + "?error=Invalid+Captcha");
                        return;
                    }
                }
                chain.doFilter(request, response);
            }, UsernamePasswordAuthenticationFilter.class)
            .addFilterAt(loginFilter, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/favicon.ico", "/favicon.svg", "/login", "/forgot-password", "/reset-password", "/student-login",
                        "/student-send-otp", "/student-verify-otp").permitAll()
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers("/staff/**").hasAuthority("ROLE_STAFF")
                .requestMatchers("/departments/**").hasAnyAuthority("ROLE_STAFF", "ROLE_ADMIN")
                .requestMatchers("/classes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_STAFF")
                .requestMatchers("/student/**").hasAuthority("ROLE_STUDENT")
                .requestMatchers("/attendance/**").hasAnyAuthority("ROLE_ADMIN","ROLE_STAFF")
                .anyRequest().permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout")
                    .invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .headers(headers -> headers.cacheControl(HeadersConfigurer.CacheControlConfig::disable));
        return http.build();
    }
}
