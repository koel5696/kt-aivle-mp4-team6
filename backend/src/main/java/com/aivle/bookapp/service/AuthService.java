package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Role;
import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.dto.request.SigninRequest;
import com.aivle.bookapp.dto.request.SignupRequest;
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
    public User signup(SignupRequest request) {
        String adjustedEmail = adjustEmailString(request.email());
        String password = request.password();
        if(userRepository.existsByEmail(adjustedEmail)){
            throw new UserException(UserErrorCode.DUPLICATE_EMAIL);
        }
        if(!password.equals(request.passwordConfirm())){
            throw new UserException(UserErrorCode.PASSWORD_MISMATCH);
        }

        User newUser = new User(adjustedEmail, passwordEncoder.encode(password), request.name(), Role.USER);
        return userRepository.save(newUser);
    }

    // A-02 로그인
    public User signin(SigninRequest request){
        User user = userRepository.findByEmail(adjustEmailString(request.email())).orElseThrow(
                ()-> new UserException(UserErrorCode.UNAUTHORIZED));

        if(!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new UserException(UserErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    private String adjustEmailString(String email){
        return email.trim().toLowerCase();
    }
}
