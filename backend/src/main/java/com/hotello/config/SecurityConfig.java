package com.hotello.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity // Kích hoạt Spring Security
public class SecurityConfig {

    /**
     * Cấu hình SecurityFilterChain để định nghĩa các quy tắc bảo mật.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Tắt CSRF (Thường cần thiết cho các API backend stateless)
            .csrf(csrf -> csrf.disable())
            
            // Tắt cơ chế chứng thực (authentication) mặc định của Spring Security
            // Lệnh này cho phép truy cập tất cả các request mà KHÔNG cần xác thực
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().permitAll()
            );

        return http.build();
    }

    /**
     * Define the PasswordEncoder bean for the entire application.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}