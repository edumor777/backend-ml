package com.emr.mercaditolibre.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emr.mercaditolibre.dto.AdminVentaResponse;
import com.emr.mercaditolibre.dto.CompraRequest;
import com.emr.mercaditolibre.dto.CompraResponse;
import com.emr.mercaditolibre.dto.EstadoVentaRequest;
import com.emr.mercaditolibre.modelo.VentaEntity;
import com.emr.mercaditolibre.service.ProcesarVentaService;
import com.emr.mercaditolibre.service.TicketPdfService;
import com.emr.mercaditolibre.service.VentaService;

@RestController
@RequestMapping("/api/v1/ventas")
//@CrossOrigin(origins = "http://localhost:5173")
public class VentaController {

    private final VentaService servicio;
    private final ProcesarVentaService procesarVentaService;
    private final TicketPdfService ticketPdfService;

    public VentaController(
            VentaService servicio,
            ProcesarVentaService procesarVentaService,
            TicketPdfService ticketPdfService) {
        this.servicio = servicio;
        this.procesarVentaService = procesarVentaService;
        this.ticketPdfService = ticketPdfService;
    }

    // Lista completa para el panel del administrador.
    @GetMapping("/")
    public ResponseEntity<List<AdminVentaResponse>> listar() {
        return ResponseEntity.ok(servicio.obtenerVentasAdmin());
    }

    // Compras del cliente autenticado.
    @GetMapping("/mis-compras")
    public ResponseEntity<List<CompraResponse>> listarMisCompras(Authentication authentication) {
        return ResponseEntity.ok(
                procesarVentaService.obtenerComprasCliente(authentication.getName()));
    }


    @GetMapping("/{id}/ticket")
    public ResponseEntity<?> descargarTicket(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            byte[] pdf = ticketPdfService.generarTicket(id, authentication);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=mercadito-libre-ticket-" + id + ".pdf")
                    .contentLength(pdf.length)
                    .body(pdf);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaEntity> obtenerDettalles(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.ObtenerPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<VentaEntity> eliminar(@PathVariable Long id) {
        servicio.eliminarVenta(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/")
    public ResponseEntity<VentaEntity> crear(@RequestBody VentaEntity venta) {
        VentaEntity nuevo = servicio.guardarVenta(venta);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
    }

    @PostMapping("/comprar")
    public ResponseEntity<?> comprar(
            @RequestBody CompraRequest compra,
            Authentication authentication) {
        try {
            CompraResponse venta = procesarVentaService.procesarCompra(
                    compra, authentication.getName());
            return new ResponseEntity<>(venta, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarCompraCliente(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            servicio.cancelarVentaCliente(id, authentication.getName());
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Long id,
            @RequestBody EstadoVentaRequest request) {
        try {
            return ResponseEntity.ok(
                    servicio.actualizarEstado(id, request.getEstadoPago()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody VentaEntity venta) {
        try {
            VentaEntity ventaAct = servicio.actualizarVenta(id, venta);
            return ResponseEntity.ok(ventaAct);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
}
