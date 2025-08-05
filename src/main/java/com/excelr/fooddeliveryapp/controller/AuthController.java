package com.excelr.fooddeliveryapp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.excelr.fooddeliveryapp.dto.UserRegisterRequestDTO;
import com.excelr.fooddeliveryapp.dto.auth.AuthRequest;
import com.excelr.fooddeliveryapp.dto.auth.AuthResponse;
import com.excelr.fooddeliveryapp.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
        @RequestBody @Valid UserRegisterRequestDTO userRegisterRequestDTO
    ) {
        AuthResponse response = authService.register(userRegisterRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


       @PostMapping("/authenticate")
       public ResponseEntity<AuthResponse> authenticate(
    		   @RequestBody @Valid AuthRequest authRequest ){
    	   AuthResponse response = authService.authentic(authRequest);
    	   return  ResponseEntity.ok(response);
       }
}