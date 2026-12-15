package com.cibertec.nikkei.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String EMAIL = "qa@example.test";
    private static final String CLAVE = "solo-prueba-una-clave-de-mas-de-32-bytes";

    @Test void claveNoConfiguradaPermiteFirmarYValidar() {
        var servicio = new JwtService("", 60_000);
        var token = servicio.generateToken(EMAIL, "ADMIN");
        assertEquals(EMAIL, servicio.extractValidSubject(token).orElseThrow());
    }

    @Test void clavesTemporalesSonDiferentesPorProceso() {
        var primero = new JwtService("", 60_000);
        var segundo = new JwtService(" ", 60_000);
        assertTrue(segundo.extractValidSubject(primero.generateToken(EMAIL, "ADMIN")).isEmpty());
    }

    @Test void claveConfiguradaPermiteConservarSesion() {
        var primero = new JwtService(CLAVE, 60_000);
        var segundo = new JwtService(CLAVE, 60_000);
        assertEquals(EMAIL, segundo.extractValidSubject(primero.generateToken(EMAIL, "ADMIN")).orElseThrow());
    }

    @Test void configuracionInseguraSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("corta", 60_000));
        assertThrows(IllegalArgumentException.class, () -> new JwtService("", 0));
    }
}
