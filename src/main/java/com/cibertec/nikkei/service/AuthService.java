package com.cibertec.nikkei.service;

import com.cibertec.nikkei.dto.AuthResponse;
import com.cibertec.nikkei.dto.LoginRequest;
import com.cibertec.nikkei.dto.RegisterRequest;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);

    AuthResponse getCurrentUser(String email);
}
