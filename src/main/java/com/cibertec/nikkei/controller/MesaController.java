package com.cibertec.nikkei.controller;

import com.cibertec.nikkei.dto.MesaRequest;
import com.cibertec.nikkei.dto.MesaResponse;
import com.cibertec.nikkei.service.MesaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mesas")
@RequiredArgsConstructor
public class MesaController {

    private final MesaService servicioMesas;

    @GetMapping
    public ResponseEntity<List<MesaResponse>> consultarMesas(
            @RequestParam(name = "soloDisponibles", defaultValue = "false") boolean soloDisponibles) {
        return ResponseEntity.ok(servicioMesas.listarTodas(soloDisponibles));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MesaResponse> buscarMesa(@PathVariable Long id) {
        return ResponseEntity.ok(servicioMesas.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<MesaResponse> registrarMesa(@Valid @RequestBody MesaRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioMesas.crear(datos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MesaResponse> modificarMesa(
            @PathVariable Long id, @Valid @RequestBody MesaRequest datos) {
        return ResponseEntity.ok(servicioMesas.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrarMesa(@PathVariable Long id) {
        servicioMesas.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
