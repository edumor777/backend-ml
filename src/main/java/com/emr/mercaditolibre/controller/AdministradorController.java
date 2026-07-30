package com.emr.mercaditolibre.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emr.mercaditolibre.dto.AdministradorResponse;
import com.emr.mercaditolibre.dto.RegistroRequest;
import com.emr.mercaditolibre.modelo.UsuarioEntity;
import com.emr.mercaditolibre.service.UsuarioService;

@RestController
@RequestMapping(
        "/api/v1/admin/administradores")
public class AdministradorController {

    private final UsuarioService usuarioService;

    public AdministradorController(
            UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<
            List<AdministradorResponse>> listar() {

        List<AdministradorResponse> respuesta =
                usuarioService
                        .obtenerAdministradores()
                        .stream()
                        .map(AdministradorResponse::new)
                        .toList();

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping
    public ResponseEntity<?> crear(
            @RequestBody RegistroRequest request) {

        try {
            UsuarioEntity administrador =
                    usuarioService
                            .crearAdministrador(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new AdministradorResponse(
                            administrador));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }
}