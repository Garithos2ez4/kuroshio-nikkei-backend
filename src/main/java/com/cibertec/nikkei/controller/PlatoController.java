package com.cibertec.nikkei.controller;

import com.cibertec.nikkei.dto.PlatoRequest;
import com.cibertec.nikkei.dto.PlatoResponse;
import com.cibertec.nikkei.service.PlatoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
@RequiredArgsConstructor
public class PlatoController {

    private final PlatoService servicioPlatos;

    @GetMapping
    public ResponseEntity<List<PlatoResponse>> consultarCarta(
            @RequestParam(name = "soloDisponibles", defaultValue = "false") boolean soloDisponibles) {
        return ResponseEntity.ok(servicioPlatos.listarTodos(soloDisponibles));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlatoResponse> buscarPlato(@PathVariable Long id) {
        return ResponseEntity.ok(servicioPlatos.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PlatoResponse> registrarPlato(@Valid @RequestBody PlatoRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioPlatos.crear(datos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlatoResponse> modificarPlato(
            @PathVariable Long id,
            @Valid @RequestBody PlatoRequest datos) {
        return ResponseEntity.ok(servicioPlatos.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrarPlato(@PathVariable Long id) {
        servicioPlatos.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
