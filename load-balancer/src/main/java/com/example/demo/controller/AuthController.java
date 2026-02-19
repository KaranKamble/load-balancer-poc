package com.example.demo.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.config.security.JwtUtil;
import com.example.demo.dto.ResponseDTO;

import jakarta.validation.constraints.NotBlank;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@Validated
public class AuthController {

	private final JwtUtil jwtUtil;
	
	public AuthController(JwtUtil jwtUtil) {
		this.jwtUtil = jwtUtil;
	}
	
    @PostMapping("/login")
    public Mono<ResponseDTO<String>> login(@RequestParam @NotBlank String username) {
        String token = jwtUtil.generateToken(username);
        return Mono.just(new ResponseDTO<>("success", token));
    }
}