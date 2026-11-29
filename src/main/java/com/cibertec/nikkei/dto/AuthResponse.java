package com.cibertec.nikkei.dto;

public record AuthResponse(
        String token,
        String tipo,
        Long id,
        String nombreCompleto,
        String email,
        String rol
) {
}
