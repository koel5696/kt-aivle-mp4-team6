package com.aivle.bookapp.service;

import com.aivle.bookapp.global.exception.UserNotFoundException;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aivle.bookapp.domain.User;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User findById(Long id) {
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

//    public User create(String email){
//
//    }
}
