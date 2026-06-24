package com.AI.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AI.dto.LoginRequest;
import com.AI.dto.RegisterRequest;
import com.AI.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    

    public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}


	@PostMapping("/register")
    public String register(
            @RequestBody RegisterRequest request) {

        authService.register(request);

        return "User Registered";
    }
	@PostMapping("/login")
	public String login(
	        @RequestBody LoginRequest request) {

	    return authService.login(request);
	}
}