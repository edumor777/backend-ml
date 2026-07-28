package com.emr.mercaditolibre.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.emr.mercaditolibre.dto.RegistroRequest;
import com.emr.mercaditolibre.dto.PerfilResponse;
import com.emr.mercaditolibre.dto.PerfilUpdateRequest;
import com.emr.mercaditolibre.modelo.ClienteEntity;
import com.emr.mercaditolibre.modelo.Rol;
import com.emr.mercaditolibre.modelo.UsuarioEntity;
import com.emr.mercaditolibre.repository.ClienteRepository;
import com.emr.mercaditolibre.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioEntity saveUsuario(RegistroRequest request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("El nombre del usuario ya está en uso");
        }

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setUsername(request.getUsername());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setNombre(request.getNombre());
        usuario.setDireccion(request.getDireccion());
        usuario.setTelefono(request.getTelefono());

        Rol rol = Rol.ROLE_CLIENTE;
        if (request.getRol() != null && request.getRol().equalsIgnoreCase("ROLE_ADMIN")) {
            rol = Rol.ROLE_ADMIN;
        }
        usuario.setRol(rol);
        UsuarioEntity saveUsuario = usuarioRepository.save(usuario);

        if (rol == Rol.ROLE_CLIENTE) {
            ClienteEntity cliente = new ClienteEntity();
            cliente.setNombre(request.getNombre());
            cliente.setEmail(request.getUsername());
            cliente.setDireccion(request.getDireccion());
            cliente.setTelefono(request.getTelefono());
            clienteRepository.save(cliente);
        }
        return saveUsuario;
    }

    @Transactional
    public PerfilResponse actualizarPerfil(String username, PerfilUpdateRequest request) {
        UsuarioEntity usuario = obtenerPorUsername(username);
        if (request.getNombre() != null && !request.getNombre().isBlank()) {
            usuario.setNombre(request.getNombre().trim());
        }
        usuario.setDireccion(request.getDireccion());
        usuario.setTelefono(request.getTelefono());
        UsuarioEntity guardado = usuarioRepository.save(usuario);

        if (guardado.getRol() == Rol.ROLE_CLIENTE) {
            clienteRepository.findByEmail(username).ifPresent(cliente -> {
                cliente.setNombre(guardado.getNombre());
                cliente.setDireccion(guardado.getDireccion());
                cliente.setTelefono(guardado.getTelefono());
                clienteRepository.save(cliente);
            });
        }
        return convertirPerfil(guardado);
    }

    public PerfilResponse obtenerPerfil(String username) {
        return convertirPerfil(obtenerPorUsername(username));
    }

    private PerfilResponse convertirPerfil(UsuarioEntity usuario) {
        return new PerfilResponse(usuario.getId(), usuario.getUsername(), usuario.getNombre(),
                usuario.getDireccion(), usuario.getTelefono(), usuario.getRol().name());
    }

    public UsuarioEntity obtenerPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
    }
}
