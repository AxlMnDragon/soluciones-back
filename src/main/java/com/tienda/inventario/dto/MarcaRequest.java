package com.tienda.inventario.dto;

public class MarcaRequest {
    private String nombre;
    private Boolean estado;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
