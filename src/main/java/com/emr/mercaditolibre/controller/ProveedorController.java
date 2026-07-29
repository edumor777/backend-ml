package com.emr.mercaditolibre.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.emr.mercaditolibre.modelo.ProveedorEntity;
import com.emr.mercaditolibre.service.ProveedorService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/proveedores")//mapero general de proveedor
//@CrossOrigin(origins = "http://localhost:5173")//permiso a reacti
@RequiredArgsConstructor
public class ProveedorController {
    private final ProveedorService servicio;


    //endopoit ver todos los proveedores
    @GetMapping("/")
    public ResponseEntity<List<ProveedorEntity>> listar() {
        return ResponseEntity.ok(servicio.obtenerTodos());
    }

    //consultar por id
    @GetMapping("/{id}")
    public ResponseEntity<ProveedorEntity> obtenerDettalles(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.ObtenerPorId(id)); //200
    }
    
    //eliminar por id
    @DeleteMapping("/{id}")
    public ResponseEntity<ProveedorEntity> eliminar(@PathVariable Long id) {
        servicio.eliminarProveedor(id);
        return ResponseEntity.noContent().build(); //204 no content
    }

    //agregar
    @PostMapping("/")
    public ResponseEntity<ProveedorEntity> crear(@RequestBody ProveedorEntity proveedor) {
        ProveedorEntity nuevo = servicio.guardarProveedor(proveedor);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED); //201 created
    }

    //actualizar
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody ProveedorEntity proveedor) {
        try{
        ProveedorEntity proveedorAct = servicio.actualizarProveedor(id, proveedor);

        return ResponseEntity.ok(proveedorAct); //200 ok

        }catch(RuntimeException e) {
                return ResponseEntity.status(404).body(e.getMessage()); //404 not found
            }
    }

}