package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Almacen;
import java.time.LocalDateTime;

public class AlmacenResponse {
    private Long idAlmacen;
    private String nombre;
    private String ubicacion;
    private String descripcion;
    private Boolean estado;
    private LocalDateTime fechaRegistro;

    public static AlmacenResponse fromEntity(Almacen almacen) {
        if (almacen == null) return null;
        AlmacenResponse response = new AlmacenResponse();
        response.idAlmacen = almacen.getIdAlmacen();
        response.nombre = almacen.getNombre();
        response.ubicacion = almacen.getUbicacion();
        response.descripcion = almacen.getDescripcion();
        response.estado = almacen.getEstado();
        response.fechaRegistro = almacen.getFechaRegistro();
        return response;
    }

    public Long getIdAlmacen() { return idAlmacen; }
    public String getNombre() { return nombre; }
    public String getUbicacion() { return ubicacion; }
    public String getDescripcion() { return descripcion; }
    public Boolean getEstado() { return estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}