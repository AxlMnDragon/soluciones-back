package com.tienda.inventario.security;

import com.tienda.inventario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    private final UsuarioRepository usuarioRepository;

    public PermissionService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Set<String> obtenerPermisos(String username) {
        return usuarioRepository.findByNombreUsuarioConOpciones(username)
                .map(usuario -> usuario.getRol() == null ? Set.<String>of() : usuario.getRol().getOpciones()
                        .stream()
                        .map(op -> op.getCodigo())
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    public boolean tienePermiso(String username, String codigo) {
        return obtenerPermisos(username).contains(codigo);
    }
}
