package com.emr.mercaditolibre.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emr.mercaditolibre.dto.ConfirmarPagoRequest;
import com.emr.mercaditolibre.dto.PagoRequest;
import com.emr.mercaditolibre.modelo.VentaEntity;
import com.emr.mercaditolibre.service.VentaService;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

@RestController
@RequestMapping("/api/v1/pagos")
public class PagoController {
    @Value("${stripe.apikey.secret:}")
    private String stripeSecretKey;

    private final VentaService ventaService;

    public PagoController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @PostMapping("/crear-intencion")
    public ResponseEntity<?> crearIntencion(@RequestBody PagoRequest peticion, Authentication authentication) {
        try {
            validarConfiguracion();
            VentaEntity venta = ventaService.obtenerVentaCliente(peticion.getIdVenta(), authentication.getName());
            if ("PAGADO".equalsIgnoreCase(venta.getEstadoPago())) {
                return ResponseEntity.badRequest().body("Esta venta ya fue pagada.");
            }

            Stripe.apiKey = stripeSecretKey;
            long montoCentavos = BigDecimal.valueOf(venta.getTotal())
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(montoCentavos)
                    .setCurrency(peticion.getMoneda() == null ? "mxn" : peticion.getMoneda().toLowerCase())
                    .setDescription("Mercadito Libre - venta #" + venta.getId())
                    .putMetadata("id_venta", venta.getId().toString())
                    .putMetadata("cliente", authentication.getName())
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build())
                    .build();

            PaymentIntent intent = PaymentIntent.create(params);
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("clientSecret", intent.getClientSecret());
            respuesta.put("paymentIntentId", intent.getId());
            return ResponseEntity.ok(respuesta);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/confirmar-pago/{idVenta}")
    public ResponseEntity<?> confirmarPago(@PathVariable Long idVenta,
            @RequestBody ConfirmarPagoRequest request,
            Authentication authentication) {
        try {
            validarConfiguracion();
            VentaEntity venta = ventaService.obtenerVentaCliente(idVenta, authentication.getName());
            Stripe.apiKey = stripeSecretKey;
            PaymentIntent intent = PaymentIntent.retrieve(request.getPaymentIntentId());

            String ventaMetadata = intent.getMetadata().get("id_venta");
            if (!venta.getId().toString().equals(ventaMetadata)) {
                return ResponseEntity.badRequest().body("El pago no corresponde a esta venta.");
            }
            if (!"succeeded".equals(intent.getStatus())) {
                return ResponseEntity.badRequest().body("Stripe todavía no confirma el pago.");
            }
            return ResponseEntity.ok(ventaService.confirmarPago(idVenta));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    private void validarConfiguracion() {
        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            throw new IllegalStateException("Configura la variable STRIPE_SECRET_KEY antes de cobrar.");
        }
    }
}
