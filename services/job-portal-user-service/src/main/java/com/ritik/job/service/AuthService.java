package com.ritik.job.service;

import com.ritik.job.payload.AuthResponse;
import com.ritik.job.payload.LoginRequest;
import com.ritik.job.payload.SingupRequest;

public interface AuthService {

  AuthResponse signup(SingupRequest request) throws Exception;

  AuthResponse login(LoginRequest request) throws Exception;
}
