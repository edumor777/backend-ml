package com.emr.mercaditolibre.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.emr.mercaditolibre.modelo.ProveedorEntity;
import com.emr.mercaditolibre.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProveedorService {
    private final ProveedorRepository repository;
    
//Buscar todos los Proveedores
@Transactional(readOnly = true)
public List<ProveedorEntity> obtenerTodos(){
    return repository.findAll();}

//Buscar por Id
    @Transactional(readOnly = true)
    public ProveedorEntity ObtenerPorId(Long id) {
        return repository.findById(id).orElseThrow
        (() -> new RuntimeException("Proveedor no encontrado"+id));
    }
//Guardad un registro
    @Transactional
    public ProveedorEntity guardarProveedor(ProveedorEntity proveedor){
        return repository.save(proveedor);
        //Aqui pueden ir todas las validaciones
    }
//Eliminar un Proveedor
     @Transactional
    public void eliminarProveedor(Long id) {
        if(!repository.existsById(id)){
            throw new RuntimeException("No se puede eliminar");
        }   
        repository.deleteById (id);
    }

    //Actualizar Proveedor
    @Transactional
    public ProveedorEntity actualizarProveedor(Long id, ProveedorEntity detalleProveedorEntity){
        ProveedorEntity proveedorExistente = repository.findById(id)
        .orElseThrow(()-> new RuntimeException("Proveedor no existente !"));


        BeanUtils.copyProperties(detalleProveedorEntity, proveedorExistente, "id");
        return repository.save (proveedorExistente);
    }


}