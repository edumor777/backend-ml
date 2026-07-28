package com.emr.mercaditolibre.dto;

import lombok.Data;

@Data
public class ConfirmarPagoRequest {
    private String paymentIntentId;
}
