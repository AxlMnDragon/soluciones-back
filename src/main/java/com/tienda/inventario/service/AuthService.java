package com.tienda.inventario.service;

import com.tienda.inventario.dto.LoginResponse;
import com.tienda.inventario.entity.Opcion;
import com.tienda.inventario.entity.Usuario;
import com.tienda.inventario.repository.UsuarioRepository;
import com.tienda.inventario.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public AuthService(UsuarioRepository usuarioRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder,
                       AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    public LoginResponse login(String username, String password) {

        Usuario u = usuarioRepository.findByNombreUsuarioConOpciones(username)
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        if (u.getEstado() == null || !u.getEstado()) {
            throw new RuntimeException("Usuario inactivo");
        }

        if (!passwordEncoder.matches(password, u.getPassword())) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        if (u.getRol() == null) {
            throw new RuntimeException("Usuario sin rol asignado");
        }

        String rol = u.getRol().getNombreRol();

        String token = jwtService.generarToken(u.getNombreUsuario(), rol, u.getIdUsuario());

        List<String> opciones = (u.getRol().getOpciones() == null)
                ? List.of()
                : u.getRol().getOpciones()
                        .stream()
                        .filter(o -> o != null && o.getCodigo() != null)
                        .map(Opcion::getCodigo)
                        .toList();

        auditoriaService.registrar(
                u.getNombreUsuario(),
                "LOGIN",
                "usuarios",
                u.getIdUsuario().toString(),
                null,
                "{\"nombreUsuario\":\"" + u.getNombreUsuario() + "\",\"rol\":\"" + rol + "\"}",
                "AUTH",
                "Inicio de sesion exitoso"
        );

        return new LoginResponse(
                token,
                rol,
                u.getNombreEmpleado(),
                u.getNombreUsuario(),
                opciones
        );
    }
}
