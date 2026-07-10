package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Proveedor;
import java.time.LocalDateTime;

public class ProveedorResponse {
    private Long idProveedor;
    private String nombreProveedor;
    private String ruc;
    private String telefono;
    private String correo;
    private String direccion;
    private String comentario;
    private Boolean estado;
    private LocalDateTime fechaRegistro;

    public ProveedorResponse(Long idProveedor, String nombreProveedor, String ruc, String telefono,
                             String correo, String direccion, String comentario, Boolean estado, LocalDateTime fechaRegistro) {
        this.idProveedor = idProveedor;
        this.nombreProveedor = nombreProveedor;
        this.ruc = ruc;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.comentario = comentario;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public static ProveedorResponse fromEntity(Proveedor proveedor) {
        if (proveedor == null) return null;
        return new ProveedorResponse(
                proveedor.getIdProveedor(),
                proveedor.getNombreProveedor(),
                proveedor.getRuc(),
                proveedor.getTelefono(),
                proveedor.getCorreo(),
                proveedor.getDireccion(),
                proveedor.getComentario(),
                proveedor.getEstado(),
                proveedor.getFechaRegistro()
        );
    }

    public Long getIdProveedor() { return idProveedor; }
    public String getNombreProveedor() { return nombreProveedor; }
    public String getRuc() { return ruc; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getDireccion() { return direccion; }
    public String getComentario() { return comentario; }
    public Boolean getEstado() { return estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}