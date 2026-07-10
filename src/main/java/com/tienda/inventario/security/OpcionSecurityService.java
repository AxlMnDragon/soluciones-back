package com.tienda.inventario.security;

import com.tienda.inventario.entity.Usuario;
import com.tienda.inventario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OpcionSecurityService {

    private final UsuarioRepository usuarioRepository;

    public OpcionSecurityService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public boolean tieneOpcion(String username, String codigoOpcion) {

        Usuario usuario = usuarioRepository.findByNombreUsuario(username)
                .orElse(null);

        if (usuario == null || usuario.getRol() == null) {
            return false;
        }

        Set<String> opciones = usuario.getRol()
                .getOpciones()
                .stream()
                .map(o -> o.getCodigo())
                .collect(Collectors.toSet());

        return opciones.contains(codigoOpcion);
    }
}