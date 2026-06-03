package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.example.demo.jwt.JwtUtil;
import com.example.demo.dto.TransferRequest;
import com.example.demo.dto.LoginResponse;
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public String signup(@RequestBody User user) {

        if(userRepository.findByEmail(user.getEmail()) != null){
            return "Email Already Exists";
        }

        user.setPassword(
                passwordEncoder.encode(
                        user.getPassword()
                )
        );

        userRepository.save(user);

        return "User Registered Successfully";
    }

    @PostMapping("/login")
    public Object login(
            @RequestBody User loginUser
    ) {

        User user =
                userRepository.findByEmail(
                        loginUser.getEmail()
                );

        if(user == null){
            return "User Not Found";
        }

        boolean match =
                passwordEncoder.matches(
                        loginUser.getPassword(),
                        user.getPassword()
                );

        if(!match){
            return "Invalid Password";
        }

        String token =
                JwtUtil.generateToken(
                        user.getEmail()
                );

        return new LoginResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}