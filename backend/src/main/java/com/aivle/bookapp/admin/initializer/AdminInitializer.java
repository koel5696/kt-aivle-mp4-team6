package com.aivle.bookapp.admin.initializer;

import com.aivle.bookapp.domain.Role;
import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 앱 시작 시 관리자 계정을 한 번 만든다.
 * 계정 정보는 .env의 ADMIN_EMAIL, ADMIN_PASSWORD에서 읽고, 값이 없으면 만들지 않는다.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdminInitializer {

    // 콜론 뒤가 비어 있으면, 값이 없을 때 빈 문자열이 들어간다 (CI처럼 .env가 없어도 앱이 뜸)
    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initAdmin() {
        return args -> {
            // 값이 없으면 건너뜀 (빈 이메일 관리자가 생기는 것 방지)
            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                log.info("ADMIN_EMAIL/ADMIN_PASSWORD가 없어 관리자 계정 생성을 건너뜁니다.");
                return;
            }

            // 이미 있으면 다시 만들지 않음 (재시작해도 한 개만 유지)
            if (userRepository.existsByEmail(adminEmail)) {
                return;
            }

            User admin = new User(adminEmail, passwordEncoder.encode(adminPassword), "관리자", Role.ADMIN);
            userRepository.save(admin);
            log.info("관리자 계정을 생성했습니다.");
        };
    }
}
