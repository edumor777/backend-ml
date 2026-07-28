package com.emr.mercaditolibre.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.emr.mercaditolibre.modelo.VentaEntity;

@Repository
public interface VentaRepository extends JpaRepository<VentaEntity, Long> {
    List<VentaEntity> findByClienteEmailOrderByFechaDesc(String email);
    List<VentaEntity> findByClienteId(Long clienteId);
    List<VentaEntity> findAllByOrderByFechaDesc();
}
