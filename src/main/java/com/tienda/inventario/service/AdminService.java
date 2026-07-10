package com.tienda.inventario.service;

import com.tienda.inventario.dto.CrearUsuarioRequest;
import com.tienda.inventario.entity.Usuario;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final UsuarioService usuarioService;

    public AdminService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public Usuario crearUsuario(CrearUsuarioRequest request) {
        return usuarioService.crear(request);
    }
}
