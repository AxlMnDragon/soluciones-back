package com.tienda.inventario.controller;

import com.tienda.inventario.dto.CrearUsuarioRequest;
import com.tienda.inventario.dto.UsuarioResponse;
import com.tienda.inventario.security.JwtService;
import com.tienda.inventario.service.UsuarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("@permissionService.tienePermiso(authentication.name, 'USUARIOS')")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public UsuarioController(UsuarioService usuarioService, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar()
                .stream()
                .map(UsuarioResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return UsuarioResponse.fromEntity(usuarioService.obtener(id));
    }

    @PostMapping
    public UsuarioResponse crear(@RequestBody CrearUsuarioRequest request) {
        return UsuarioResponse.fromEntity(usuarioService.crear(request));
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(
            @PathVariable Long id,
            @RequestBody CrearUsuarioRequest request,
            @RequestHeader("Authorization") String authHeader
    ) {

        String token = authHeader.substring(7);
        Long userIdLogueado = jwtService.extraerUserId(token);

        return UsuarioResponse.fromEntity(
                usuarioService.actualizar(id, request, userIdLogueado)
        );
    }

    @DeleteMapping("/{id}")
    public void eliminar(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {

        String token = authHeader.substring(7);
        Long userIdLogueado = jwtService.extraerUserId(token);

        usuarioService.eliminar(id, userIdLogueado);
    }
}
