package com.emr.mercaditolibre.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emr.mercaditolibre.dto.PerfilResponse;
import com.emr.mercaditolibre.dto.PerfilUpdateRequest;
import com.emr.mercaditolibre.service.UsuarioService;

@RestController
@RequestMapping("/api/v1/perfil")
public class PerfilController {
    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<PerfilResponse> obtener(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.obtenerPerfil(authentication.getName()));
    }

    @PutMapping
    public ResponseEntity<PerfilResponse> actualizar(
            Authentication authentication,
            @RequestBody PerfilUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(authentication.getName(), request));
    }
}
