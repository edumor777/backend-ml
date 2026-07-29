package com.emr.mercaditolibre.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.emr.mercaditolibre.modelo.DetalleVentaEntity;
import com.emr.mercaditolibre.service.DetalleVentaService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/detalle_venta")//mapero general de los detalles de venta
//@CrossOrigin(origins = "https://localhost:5173")//permiso a reacti
@RequiredArgsConstructor

public class DetalleVentaController {
    private final DetalleVentaService servicio;


    //endopoit ver todos los detalles de venta
    @GetMapping("/")
    public ResponseEntity<List<DetalleVentaEntity>> listar() {
        return ResponseEntity.ok(servicio.obtenerTodos());
    }

    //consultar por id
    @GetMapping("/{id}")
    public ResponseEntity<DetalleVentaEntity> obtenerDettalles(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.ObtenerPorId(id)); //200
    }
    
    //eliminar por id
    @DeleteMapping("/{id}")
    public ResponseEntity<DetalleVentaEntity> eliminar(@PathVariable Long id) {
        servicio.eliminarDetalleVenta(id);
        return ResponseEntity.noContent().build(); //204 no content
    }

    //agregar
    @PostMapping("/")
    public ResponseEntity<DetalleVentaEntity> crear(@RequestBody DetalleVentaEntity detalleventa) {
        DetalleVentaEntity nuevo = servicio.guardarDetalleVenta(detalleventa);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED); //201 created
    }

    //actualizar
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody DetalleVentaEntity detalleventa) {
        try{
        DetalleVentaEntity detalleventaAct = servicio.actualizarDetalleVenta(id, detalleventa);

        return ResponseEntity.ok(detalleventaAct); //200 ok

        }catch(RuntimeException e) {
                return ResponseEntity.status(404).body(e.getMessage()); //404 not found
            }
    }

}