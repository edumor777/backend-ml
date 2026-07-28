package com.emr.mercaditolibre.service;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emr.mercaditolibre.modelo.ClienteEntity;
import com.emr.mercaditolibre.modelo.VentaEntity;
import com.emr.mercaditolibre.repository.ClienteRepository;
import com.emr.mercaditolibre.repository.UsuarioRepository;
import com.emr.mercaditolibre.repository.VentaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {
    private final ClienteRepository repository;
    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<ClienteEntity> obtenerTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public ClienteEntity ObtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado " + id));
    }

    @Transactional
    public ClienteEntity guardarCliente(ClienteEntity cliente) {
        return repository.save(cliente);
    }

    @Transactional
    public void eliminarCliente(Long id) {
        ClienteEntity cliente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede eliminar: cliente no encontrado."));

        List<VentaEntity> ventas = ventaRepository.findByClienteId(id);
        for (VentaEntity venta : ventas) {
            venta.setCliente(null);
        }
        ventaRepository.saveAll(ventas);
        usuarioRepository.findByUsername(cliente.getEmail())
                .ifPresent(usuarioRepository::delete);
        repository.delete(cliente);
    }

    @Transactional
    public ClienteEntity actualizarCliente(Long id, ClienteEntity detalleClienteEntity) {
        ClienteEntity clienteExistente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no existente."));

        BeanUtils.copyProperties(detalleClienteEntity, clienteExistente, "id");
        return repository.save(clienteExistente);
    }
}
