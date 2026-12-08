package com.aivle.bookapp.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

/**
 * React(별도 주소) + REST API 기준의 Spring Security 설정.
 * 로그인은 세션 기반이며, 도서 변경과 회원 정보 조회에는 로그인해야 한다.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 메서드와 상관없이 로그인 없이 접근 가능
    private static final String[] PUBLIC_URLS = {
            "/error",            // 오류 응답
            "/favicon.ico",      // 브라우저 아이콘
            "/h2-console/**",    // H2 콘솔 (개발용)
            "/auth/signup",      // 회원가입
            "/auth/signin",      // 로그인
            "/auth/csrf"          // CSRF 토큰 발급
    };

    // 조회(GET)만 로그인 없이 접근 가능
    private static final String[] PUBLIC_GET_URLS = {
            "/books",            // 도서 목록
            "/books/*"           // 도서 상세 (/books/{id}) — 한 단계만 매칭되어 /books/{id}/likes는 제외
    };

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, SecurityContextRepository securityContextRepository,
            CsrfTokenRepository csrfTokenRepository
    ) throws Exception {
        return http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .ignoringRequestMatchers("/h2-console/**"))
                .securityContext(context -> context.securityContextRepository(securityContextRepository))
                // WebConfig(CORS) 설정을 Security에서도 사용 (없으면 아무 동작 안 함)
                .cors(Customizer.withDefaults())
                // 브라우저 기본 팝업 로그인 · 화면 이동형 폼 로그인 · 기본 로그아웃 끄기 (로그인은 JSON API로 구현 예정)
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                .logout(logout -> logout.disable())
                // H2 콘솔은 화면 안 화면(frame)을 쓰므로 같은 주소에서는 허용
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_GET_URLS).permitAll()
                        .requestMatchers("/books", "/books/**", "/users/me", "/users/me/**", "/auth/signout")
                        .authenticated()
                        .anyRequest().permitAll()
                )
                // 로그인이 필요한 요청에 로그인 화면으로 보내지 않고 401만 응답 (React가 처리)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )
                .build();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    // 비밀번호 BCrypt 암호화 (회원가입 · 로그인에서 사용)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 로그인 API에서 아이디 · 비밀번호 인증에 사용
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
