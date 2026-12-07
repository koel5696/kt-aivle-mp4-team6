package com.aivle.bookapp.service;

import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.global.exception.UserNotFoundException;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aivle.bookapp.domain.User;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserResponse signup(SignupRequest req){
        String email = req.email.trim().toLower;
        if(userRepository.existsByEmail(email)){
            throw new UserException(UserErrorCode.DUPLICATE_EMAIL);
        }

        User user = new User();
        user.setEmail(email);
        user.setName(req.name);
        user.setRole(req.role);
    }

    public UserResponse findById(Long id) {
        return userRepository.findById(id).orElseThrow(()-> new UserNotFoundException(id));
    }

    @Transactional(readOnly=true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException(email));
    }




    public void delete(String email){
        User user = findByEmail(email);
        userRepository.delete(user);
    }

}
