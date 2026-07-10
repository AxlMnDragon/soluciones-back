package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Marca;
import java.time.LocalDateTime;

public class MarcaResponse {
    private Long idMarca;
    private String nombre;
    private Boolean estado;
    private LocalDateTime fechaRegistro;

    public MarcaResponse(Long idMarca, String nombre, Boolean estado, LocalDateTime fechaRegistro) {
        this.idMarca = idMarca;
        this.nombre = nombre;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public static MarcaResponse fromEntity(Marca marca) {
        if (marca == null) return null;
        return new MarcaResponse(marca.getIdMarca(), marca.getNombre(), marca.getEstado(), marca.getFechaRegistro());
    }

    public Long getIdMarca() { return idMarca; }
    public String getNombre() { return nombre; }
    public Boolean getEstado() { return estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}