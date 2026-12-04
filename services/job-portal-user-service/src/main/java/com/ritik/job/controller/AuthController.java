package com.ritik.job.controller;

import com.ritik.job.payload.AuthResponse;
import com.ritik.job.payload.LoginRequest;
import com.ritik.job.payload.SingupRequest;
import com.ritik.job.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/signup")
  public ResponseEntity<AuthResponse> signUp(@RequestBody @Valid SingupRequest request) throws Exception{
    return ResponseEntity.ok(authService.signup(request));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) throws Exception{
    return ResponseEntity.ok(authService.login(request));
  }
}
