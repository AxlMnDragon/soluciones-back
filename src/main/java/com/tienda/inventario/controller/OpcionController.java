package com.tienda.inventario.controller;

import com.tienda.inventario.entity.Opcion;
import com.tienda.inventario.entity.Usuario;
import com.tienda.inventario.repository.UsuarioRepository;
import com.tienda.inventario.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/opciones")
public class OpcionController {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public OpcionController(UsuarioRepository usuarioRepository, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    @GetMapping("/me")
    public List<String> misOpciones(HttpServletRequest request) {

        String token = request.getHeader("Authorization").substring(7);
        String username = jwtService.extraerUsername(token);

        Usuario u = usuarioRepository.findByNombreUsuarioConOpciones(username)
                .orElseThrow();

        return u.getRol()
                .getOpciones()
                .stream()
                .map(Opcion::getCodigo)
                .toList();
    }
}
