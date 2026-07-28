package com.emr.mercaditolibre.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.emr.mercaditolibre.modelo.DetalleVentaEntity;
import com.emr.mercaditolibre.repository.DetalleVentaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DetalleVentaService {
    private final DetalleVentaRepository repository;
    
//Buscar todos los detalle venta
@Transactional(readOnly = true)
public List<DetalleVentaEntity> obtenerTodos(){
    return repository.findAll();}

//Buscar por Id
    @Transactional(readOnly = true)
    public DetalleVentaEntity ObtenerPorId(Long id) {
        return repository.findById(id).orElseThrow
        (() -> new RuntimeException("Detalle venta no encontrado"+id));
    }
//Guardad un registro
    @Transactional
    public DetalleVentaEntity guardarDetalleVenta(DetalleVentaEntity detalleventa){
        return repository.save(detalleventa);
        //Aqui pueden ir todas las validaciones
    }
//Eliminar un detalle venta
     @Transactional
    public void eliminarDetalleVenta(Long id) {
        if(!repository.existsById(id)){
            throw new RuntimeException("No se puede eliminar");
        }   
        repository.deleteById (id);
    }

    //Actualizar detalle venta
    @Transactional
    public DetalleVentaEntity actualizarDetalleVenta(Long id, DetalleVentaEntity detalleVentaEntity){
        DetalleVentaEntity detalleventaExistente = repository.findById(id)
        .orElseThrow(()-> new RuntimeException("Detalle Venta no existente !"));


        BeanUtils.copyProperties(detalleVentaEntity, detalleventaExistente, "id");
        return repository.save (detalleventaExistente);
    }


}