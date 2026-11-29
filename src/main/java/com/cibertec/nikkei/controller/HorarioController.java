package com.cibertec.nikkei.controller;

import com.cibertec.nikkei.dto.HorarioResponse;
import com.cibertec.nikkei.service.HorarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioService servicioHorarios;

    @GetMapping
    public ResponseEntity<List<HorarioResponse>> consultarHorarios(
            @RequestParam(name = "soloActivos", defaultValue = "true") boolean soloActivos) {
        return ResponseEntity.ok(servicioHorarios.listarTodos(soloActivos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HorarioResponse> buscarHorario(@PathVariable Long id) {
        return ResponseEntity.ok(servicioHorarios.obtenerPorId(id));
    }
}
