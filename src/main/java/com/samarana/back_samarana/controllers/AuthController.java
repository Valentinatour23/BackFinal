package com.samarana.back_samarana.controllers;

import com.samarana.back_samarana.dto.LoginRequest;
import com.samarana.back_samarana.dto.LoginResponse;
import com.samarana.back_samarana.entities.Administrador;
import com.samarana.back_samarana.entities.Usuario;
import com.samarana.back_samarana.repositories.AdministradorRepository;
import com.samarana.back_samarana.repositories.UsuarioRepository;
import com.samarana.back_samarana.security.JWTUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AdministradorRepository administradorRepository;
    private final UsuarioRepository usuarioRepository;
    private final JWTUtil jwtUtil;

    public AuthController(AdministradorRepository administradorRepository,
                          UsuarioRepository usuarioRepository,
                          JWTUtil jwtUtil) {
        this.administradorRepository = administradorRepository;
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        // Buscar administrador
        var adminOpt = administradorRepository
                .findByUsuarioAndContrasena(request.usuario(), request.contrasena());

        if (adminOpt.isPresent()) {
            Administrador admin = adminOpt.get();
            String token = jwtUtil.generarToken(admin.getUsuario());
            return ResponseEntity.ok(
                    new LoginResponse(token, "ADMIN", admin.getUsuario())
            );
        }

        // Buscar usuario normal
        var usuarioOpt = usuarioRepository
                .findByUsuarioAndContrasena(request.usuario(), request.contrasena());

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            String token = jwtUtil.generarToken(usuario.getUsuario());
            return ResponseEntity.ok(
                    new LoginResponse(token, "USER", usuario.getUsuario())
            );
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Usuario o contraseña incorrectos.");
    }
}