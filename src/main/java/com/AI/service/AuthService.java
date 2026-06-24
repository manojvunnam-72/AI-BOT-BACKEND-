package com.AI.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.AI.Security.JwtUtil;
import com.AI.dto.LoginRequest;
import com.AI.dto.RegisterRequest;
import com.AI.entity.User;
import com.AI.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

	public void register(
            RegisterRequest request) {

        User user = new User();

        user.setUsername(
                request.getUsername());

        user.setEmail(
                request.getEmail());

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()));

        user.setRole("USER");

        userRepository.save(user);
    }
	public String login(
	        LoginRequest request) {

	    User user =
	            userRepository
	                    .findByUsername(
	                            request.getUsername())
	                    .orElseThrow(
	                            () -> new RuntimeException(
	                                    "User not found"));

	    boolean matches =
	            passwordEncoder.matches(
	                    request.getPassword(),
	                    user.getPassword());

	    if (!matches) {

	        throw new RuntimeException(
	                "Invalid Password");
	    }

	    return jwtUtil.generateToken(
	            user.getUsername());
	}
}
