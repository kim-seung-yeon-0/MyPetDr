package com.example.vetreservation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF 토큰을 쿠키로 주고, 요청할 때 헤더로 돌려받는다
                .csrf(csrf -> csrf.spa()
                        .ignoringRequestMatchers("/api/members"))
                .authorizeHttpRequests(auth -> auth
                        // 화면 파일은 누구나
                        .requestMatchers("/", "/*.html", "/js/**", "/css/**", "/error")
                        .permitAll()
                        // 수의사 정보는 누구나
                        .requestMatchers(HttpMethod.GET, "/api/vets/**").permitAll()
                        // 회원가입은 누구나
                        .requestMatchers(HttpMethod.POST, "/api/members").permitAll()
                        // 관리자 기능은 관리자만
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 나머지는 로그인한 사람만
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/api/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((request, response, exception) ->
                                response.setStatus(HttpStatus.UNAUTHORIZED.value()))
                )
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.NO_CONTENT.value()))
                )
                // 로그인이 필요한데 안 했으면 401로 답한다
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

        return http.build();
    }

    // 비밀번호 암호화 도구
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
