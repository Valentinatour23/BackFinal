package com.samarana.back_samarana.controllers;

import com.samarana.back_samarana.entities.Reserva;
import com.samarana.back_samarana.services.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @GetMapping("/listar")
    public ResponseEntity<List<Reserva>> listar() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Reserva reserva) {
        try {
            Reserva reservaGuardada = reservaService.guardar(reserva);
            return ResponseEntity.ok(reservaGuardada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/cambiar-estado/{id}")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestParam Long nuevoEstado) {
        try {
            Reserva reservaActualizada = reservaService.cambiarEstado(id, nuevoEstado);
            return ResponseEntity.ok(reservaActualizada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}