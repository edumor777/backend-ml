package com.emr.mercaditolibre.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.emr.mercaditolibre.modelo.Rol;
import com.emr.mercaditolibre.modelo.UsuarioEntity;

@Repository
public interface UsuarioRepository
        extends JpaRepository<UsuarioEntity, Long> {

    Optional<UsuarioEntity> findByUsername(
            String username);

    boolean existsByUsername(String username);

    void deleteByUsername(String username);

    List<UsuarioEntity> findByRolOrderByNombreAsc(
            Rol rol);
}