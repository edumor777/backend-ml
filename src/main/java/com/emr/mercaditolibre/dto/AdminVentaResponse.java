package com.emr.mercaditolibre.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdminVentaResponse {
    private Long id;
    private LocalDateTime fecha;
    private Double total;
    private String estadoPago;
    private Long clienteId;
    private String clienteNombre;
    private String clienteEmail;
    private List<AdminDetalleVentaResponse> detalles = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public List<AdminDetalleVentaResponse> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<AdminDetalleVentaResponse> detalles) {
        this.detalles = detalles;
    }
}
