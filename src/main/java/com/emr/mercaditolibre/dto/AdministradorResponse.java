package com.emr.mercaditolibre.dto;

import com.emr.mercaditolibre.modelo.UsuarioEntity;

public class AdministradorResponse {

    private Long id;
    private String username;
    private String nombre;
    private String telefono;

    public AdministradorResponse() {
    }

    public AdministradorResponse(
            UsuarioEntity usuario) {
        this.id = usuario.getId();
        this.username = usuario.getUsername();
        this.nombre = usuario.getNombre();
        this.telefono = usuario.getTelefono();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}