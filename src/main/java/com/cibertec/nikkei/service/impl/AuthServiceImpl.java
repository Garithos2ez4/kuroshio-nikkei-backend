package com.cibertec.nikkei.service.impl;

import com.cibertec.nikkei.dto.AuthResponse;
import com.cibertec.nikkei.dto.LoginRequest;
import com.cibertec.nikkei.dto.RegisterRequest;
import com.cibertec.nikkei.exception.BusinessException;
import com.cibertec.nikkei.exception.ResourceNotFoundException;
import com.cibertec.nikkei.model.Usuario;
import com.cibertec.nikkei.repository.UsuarioRepository;
import com.cibertec.nikkei.security.JwtService;
import com.cibertec.nikkei.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(emailNormalizado, request.password())
        );

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
        return buildAuthResponse(usuario);
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new BusinessException("Ya existe una cuenta registrada con el correo: " + emailNormalizado);
        }

        String rolAsignado = "ANFITRION";
        if (request.rol() != null && request.rol().equalsIgnoreCase("ADMIN")) {
            rolAsignado = "ADMIN";
        }

        Usuario nuevo = Usuario.builder()
                .nombreCompleto(request.nombreCompleto().trim())
                .email(emailNormalizado)
                .password(passwordEncoder.encode(request.password()))
                .rol(rolAsignado)
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(nuevo);
        return buildAuthResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado."));
        return buildAuthResponse(usuario);
    }

    private AuthResponse buildAuthResponse(Usuario usuario) {
        String token = jwtService.generateToken(usuario.getEmail(), usuario.getRol());
        return new AuthResponse(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getEmail(),
                usuario.getRol()
        );
    }
}
