package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Rol;

public class RolResponse {

    private Long idRol;
    private String nombreRol;

    public RolResponse(Long idRol, String nombreRol) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
    }

    public static RolResponse fromEntity(Rol rol) {
        if (rol == null) {
            return null;
        }
        return new RolResponse(rol.getIdRol(), rol.getNombreRol());
    }

    public Long getIdRol() {
        return idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }
}
