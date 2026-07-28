package com.emr.mercaditolibre.dto;

import lombok.Data;

@Data
public class PerfilUpdateRequest {
    private String nombre;
    private String direccion;
    private String telefono;
}
