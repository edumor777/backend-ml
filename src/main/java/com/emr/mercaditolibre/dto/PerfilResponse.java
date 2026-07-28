package com.emr.mercaditolibre.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PerfilResponse {
    private Long id;
    private String username;
    private String nombre;
    private String direccion;
    private String telefono;
    private String rol;
}
