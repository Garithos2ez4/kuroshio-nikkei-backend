package com.cibertec.nikkei.controller;

import com.cibertec.nikkei.dto.ReservaRequest;
import com.cibertec.nikkei.dto.ReservaResponse;
import com.cibertec.nikkei.model.EstadoReserva;
import com.cibertec.nikkei.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService servicioReservas;

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> consultarReservas(
            @RequestParam(name = "estado", required = false) EstadoReserva estado,
            @RequestParam(name = "q", required = false) String criterio) {
        return ResponseEntity.ok(servicioReservas.listar(estado, criterio));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscarReserva(@PathVariable Long id) {
        return ResponseEntity.ok(servicioReservas.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> registrarReserva(
            @Valid @RequestBody ReservaRequest datos,
            Authentication sesion) {
        String autor = sesion != null ? sesion.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioReservas.crear(datos, autor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponse> modificarReserva(
            @PathVariable Long id,
            @Valid @RequestBody ReservaRequest datos) {
        return ResponseEntity.ok(servicioReservas.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrarReserva(@PathVariable Long id) {
        servicioReservas.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
