package com.tienda.inventario.controller;

import com.tienda.inventario.dto.CrearUsuarioRequest;
import com.tienda.inventario.dto.UsuarioResponse;
import com.tienda.inventario.service.AdminService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/usuarios")
    public UsuarioResponse crearUsuario(@RequestBody CrearUsuarioRequest request) {
        return UsuarioResponse.fromEntity(adminService.crearUsuario(request));
    }
}
