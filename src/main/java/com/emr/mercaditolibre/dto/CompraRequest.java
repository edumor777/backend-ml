package com.emr.mercaditolibre.dto;

import java.util.ArrayList;
import java.util.List;

public class CompraRequest {
    private List<DetalleCompraRequest> detalles = new ArrayList<>();

    public CompraRequest() {
    }

    public List<DetalleCompraRequest> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleCompraRequest> detalles) {
        this.detalles = detalles;
    }
}
