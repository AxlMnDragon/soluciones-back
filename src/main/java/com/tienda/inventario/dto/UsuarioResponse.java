package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Usuario;
import java.time.LocalDateTime;

public class UsuarioResponse {

    private Long idUsuario;
    private String nombreUsuario;
    private String nombreEmpleado;
    private Boolean estado;
    private LocalDateTime fechaRegistro;
    private RolResponse rol;

    public UsuarioResponse(
            Long idUsuario,
            String nombreUsuario,
            String nombreEmpleado,
            Boolean estado,
            LocalDateTime fechaRegistro,
            RolResponse rol
    ) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.nombreEmpleado = nombreEmpleado;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
        this.rol = rol;
    }

    public static UsuarioResponse fromEntity(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombreUsuario(),
                usuario.getNombreEmpleado(),
                usuario.getEstado(),
                usuario.getFechaRegistro(),
                RolResponse.fromEntity(usuario.getRol())
        );
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public Boolean getEstado() {
        return estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public RolResponse getRol() {
        return rol;
    }
}
