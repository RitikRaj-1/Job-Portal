package com.ritik.job.service.impl;


import com.ritik.job.domain.UserRole;
import com.ritik.job.domain.UserStatus;
import com.ritik.job.mapper.UserMapper;
import com.ritik.job.modal.User;
import com.ritik.job.payload.AuthResponse;
import com.ritik.job.payload.LoginRequest;
import com.ritik.job.payload.SingupRequest;
import com.ritik.job.repository.UserRepository;
import com.ritik.job.security.CustomUserDetailService;
import com.ritik.job.security.JwtProvider;
import com.ritik.job.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtProvider jwtProvider;
  private final CustomUserDetailService customUserDetailService;

  @Override
  public AuthResponse signup(SingupRequest request) throws Exception {
    if(userRepository.existsByEmail(request.getEmail())) {
      throw new Exception("Email already registered: " + request.getEmail());
    }
    if(UserRole.ROLE_ADMIN.equals(request.getRole())) {
      throw new Exception("User cannot self-register as role admin");
    }

    User user = User.builder()
      .fullName(request.getFullName())
      .email(request.getEmail())
      .password(passwordEncoder.encode(request.getPassword()))
      .phone(request.getPhone())
      .role(request.getRole())
      .lastLogin(LocalDateTime.now())
      .status(UserStatus.ACTIVE)
      .build();

    User savedUser = userRepository.save(user);

    Authentication authentication = new UsernamePasswordAuthenticationToken(savedUser.getEmail(), savedUser.getPassword());
    String jwt = jwtProvider.generateToken(authentication, savedUser.getId());

    AuthResponse response = new AuthResponse();
    response.setTitle("Welcome " + savedUser.getFullName());
    response.setMessage("Registered successfully");
    response.setJwt(jwt);
    response.setUser(userMapper.toDto(savedUser));

    return response;
  }

  @Override
  public AuthResponse login(LoginRequest request) throws Exception {
    Authentication authentication = authenticate(request.getEmail(), request.getPassword());
    SecurityContextHolder.getContext().setAuthentication(authentication);
    User user = userRepository.findByEmail(request.getEmail());
    String jwt = jwtProvider.generateToken(authentication, user.getId());
    user.setLastLogin(LocalDateTime.now());
    userRepository.save(user);

    AuthResponse response = new AuthResponse();
    response.setTitle("Welcome back " + user.getFullName());
    response.setMessage("Loggedin successfully");
    response.setJwt(jwt);
    response.setUser(userMapper.toDto(user));
    return response;
  }

  private Authentication authenticate(String email, String password) throws Exception {
    UserDetails userDetails = customUserDetailService.loadUserByUsername(email);
    if(userDetails == null) {
      throw new Exception("User not found: " + email);
    }

    if(!passwordEncoder.matches(password, userDetails.getPassword())) {
      throw new Exception("Invalid password");
    }

    return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
  }
}
