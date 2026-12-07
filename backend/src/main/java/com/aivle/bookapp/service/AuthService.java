package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Role;
import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    //A-01 회원가입
    @Transactional
    public User signup(String email, String password, String passwordConfirm, String name, Role role) {
        String adjustedEmail = adjustEmailString(email);
        if(userRepository.existsByEmail(adjustedEmail)){
            throw new UserException(UserErrorCode.DUPLICATE_EMAIL);
        }
        if(!password.equals(passwordConfirm)){
            throw new UserException(UserErrorCode.PASSWORD_MISMATCH);
        }

        User newUser = new User(adjustedEmail, passwordEncoder.encode(password), name, role);
        return userRepository.save(newUser);
    }

    // A-02 로그인
    public User signin(String email, String password){
        User user = userRepository.findByEmail(adjustEmailString(email)).orElseThrow(
                ()-> new UserException(UserErrorCode.UNAUTHORIZED));

        if(!passwordEncoder.matches(password, user.getPassword())){
            throw new UserException(UserErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    private String adjustEmailString(String email){
        return email.trim().toLowerCase();
    }
}
