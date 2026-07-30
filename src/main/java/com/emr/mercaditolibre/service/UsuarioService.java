package com.emr.mercaditolibre.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emr.mercaditolibre.dto.PerfilResponse;
import com.emr.mercaditolibre.dto.PerfilUpdateRequest;
import com.emr.mercaditolibre.dto.RegistroRequest;
import com.emr.mercaditolibre.modelo.ClienteEntity;
import com.emr.mercaditolibre.modelo.Rol;
import com.emr.mercaditolibre.modelo.UsuarioEntity;
import com.emr.mercaditolibre.repository.ClienteRepository;
import com.emr.mercaditolibre.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioEntity saveUsuario(RegistroRequest request) {
        validarRegistro(request);

        String username = request.getUsername().trim().toLowerCase();

        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "El correo ya está registrado.");
        }

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setUsername(username);
        usuario.setPassword(
                passwordEncoder.encode(request.getPassword()));
        usuario.setNombre(request.getNombre().trim());
        usuario.setDireccion(request.getDireccion());
        usuario.setTelefono(request.getTelefono());

        // El registro público siempre crea clientes.
        usuario.setRol(Rol.ROLE_CLIENTE);

        UsuarioEntity usuarioGuardado =
                usuarioRepository.save(usuario);

        ClienteEntity cliente = new ClienteEntity();
        cliente.setNombre(usuarioGuardado.getNombre());
        cliente.setEmail(usuarioGuardado.getUsername());
        cliente.setDireccion(usuarioGuardado.getDireccion());
        cliente.setTelefono(usuarioGuardado.getTelefono());

        clienteRepository.save(cliente);

        return usuarioGuardado;
    }

    @Transactional
    public UsuarioEntity crearAdministrador(
            RegistroRequest request) {

        validarRegistro(request);

        String username = request.getUsername()
                .trim()
                .toLowerCase();

        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "El correo ya está registrado.");
        }

        UsuarioEntity administrador = new UsuarioEntity();
        administrador.setUsername(username);
        administrador.setPassword(
                passwordEncoder.encode(request.getPassword()));
        administrador.setNombre(request.getNombre().trim());
        administrador.setDireccion(request.getDireccion());
        administrador.setTelefono(request.getTelefono());
        administrador.setRol(Rol.ROLE_ADMIN);

        return usuarioRepository.save(administrador);
    }

    @Transactional(readOnly = true)
    public List<UsuarioEntity> obtenerAdministradores() {
        return usuarioRepository
                .findByRolOrderByNombreAsc(Rol.ROLE_ADMIN);
    }

    @Transactional
    public PerfilResponse actualizarPerfil(
            String username,
            PerfilUpdateRequest request) {

        UsuarioEntity usuario =
                obtenerPorUsername(username);

        if (request.getNombre() != null
                && !request.getNombre().isBlank()) {
            usuario.setNombre(request.getNombre().trim());
        }

        usuario.setDireccion(request.getDireccion());
        usuario.setTelefono(request.getTelefono());

        UsuarioEntity guardado =
                usuarioRepository.save(usuario);

        if (guardado.getRol() == Rol.ROLE_CLIENTE) {
            clienteRepository.findByEmail(username)
                    .ifPresent(cliente -> {
                        cliente.setNombre(
                                guardado.getNombre());
                        cliente.setDireccion(
                                guardado.getDireccion());
                        cliente.setTelefono(
                                guardado.getTelefono());
                        clienteRepository.save(cliente);
                    });
        }

        return convertirPerfil(guardado);
    }

    @Transactional(readOnly = true)
    public PerfilResponse obtenerPerfil(String username) {
        return convertirPerfil(
                obtenerPorUsername(username));
    }

    @Transactional(readOnly = true)
    public UsuarioEntity obtenerPorUsername(
            String username) {

        return usuarioRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado."));
    }

    private void validarRegistro(
            RegistroRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Los datos son obligatorios.");
        }

        if (request.getUsername() == null
                || request.getUsername().isBlank()) {
            throw new IllegalArgumentException(
                    "El correo es obligatorio.");
        }

        if (request.getNombre() == null
                || request.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        if (request.getPassword() == null
                || request.getPassword().length() < 6) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 6 caracteres.");
        }
    }

    private PerfilResponse convertirPerfil(
            UsuarioEntity usuario) {

        return new PerfilResponse(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getNombre(),
                usuario.getDireccion(),
                usuario.getTelefono(),
                usuario.getRol().name());
    }
}