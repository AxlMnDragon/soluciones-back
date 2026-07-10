package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Categoria;
import java.time.LocalDateTime;

public class CategoriaResponse {
    private Long idCategoria;
    private String nombre;
    private Boolean estado;
    private LocalDateTime fechaRegistro;

    public CategoriaResponse(Long idCategoria, String nombre, Boolean estado, LocalDateTime fechaRegistro) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public static CategoriaResponse fromEntity(Categoria categoria) {
        if (categoria == null) return null;
        return new CategoriaResponse(
                categoria.getIdCategoria(),
                categoria.getNombre(),
                categoria.getEstado(),
                categoria.getFechaRegistro()
        );
    }

    public Long getIdCategoria() { return idCategoria; }
    public String getNombre() { return nombre; }
    public Boolean getEstado() { return estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}