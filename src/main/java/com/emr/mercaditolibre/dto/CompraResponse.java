package com.emr.mercaditolibre.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CompraResponse {
    private Long id;
    private LocalDateTime fecha;
    private Double total;
    private String estadoPago;
    private List<DetalleCompraResponse> detalles = new ArrayList<>();

    public CompraResponse() {
    }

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

    public List<DetalleCompraResponse> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleCompraResponse> detalles) {
        this.detalles = detalles;
    }
}
