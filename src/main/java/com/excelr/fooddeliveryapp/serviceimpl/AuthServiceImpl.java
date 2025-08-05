package com.excelr.fooddeliveryapp.serviceimpl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.excelr.fooddeliveryapp.config.JwtService;
import com.excelr.fooddeliveryapp.dto.UserRegisterRequestDTO;
import com.excelr.fooddeliveryapp.dto.auth.AuthRequest;
import com.excelr.fooddeliveryapp.dto.auth.AuthResponse;
import com.excelr.fooddeliveryapp.entity.User;
import com.excelr.fooddeliveryapp.exception.ResourceNotFoundException;
import com.excelr.fooddeliveryapp.repository.UserRepository;
import com.excelr.fooddeliveryapp.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	@Override
	public AuthResponse register(UserRegisterRequestDTO request) {
		if(userRepository.findByEmail(request.getEmail()).isPresent()) {
			throw new IllegalArgumentException("Email Id is already registered");
		}

		User user= User.builder()
				.name(request.getName())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
				.role(request.getRole())
				.build();
		userRepository.save(user);

	String jwtToken = jwtService.generateToken(user);
	return AuthResponse.builder()
			.token(jwtToken)
			.message("Registration successful ")
			.build();

	}

	@Override
	public AuthResponse authentic(AuthRequest request) {
	 authenticationManager.authenticate(
			 new UsernamePasswordAuthenticationToken(request.getEmail(),
			 request.getPassword())
			 );
		User user =userRepository.findByEmail(request.getEmail())
				.orElseThrow(
						()->new ResourceNotFoundException("User not found with email " +request.getEmail())
						);

		String jwtToken= jwtService.generateToken(user);
		return AuthResponse.builder()
				.token(jwtToken)
				.message("Authentication Successful")
				.build();
	}

}
