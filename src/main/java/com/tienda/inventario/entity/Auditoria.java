package com.tienda.inventario.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria", indexes = {
        @Index(name = "idx_auditoria_fecha", columnList = "fecha"),
        @Index(name = "idx_auditoria_modulo", columnList = "modulo"),
        @Index(name = "idx_auditoria_accion", columnList = "accion")
})
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAuditoria;

    private Long idUsuario;
    private String usuario;
    private String nombreCuenta;
    private String rolUsuario;
    private String accion;
    private String entidad;
    private String entidadId;
    @Column(columnDefinition = "TEXT")
    private String valorAnterior;
    @Column(columnDefinition = "TEXT")
    private String valorNuevo;
    private String modulo;
    @Column(length = 1000)
    private String descripcion;
    private LocalDateTime fecha;

    @PrePersist
    public void prePersist() {
        this.fecha = LocalDateTime.now();
    }

    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public void setNombreCuenta(String nombreCuenta) { this.nombreCuenta = nombreCuenta; }
    public void setRolUsuario(String rolUsuario) { this.rolUsuario = rolUsuario; }
    public void setAccion(String accion) { this.accion = accion; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public void setEntidadId(String entidadId) { this.entidadId = entidadId; }
    public void setValorAnterior(String valorAnterior) { this.valorAnterior = valorAnterior; }
    public void setValorNuevo(String valorNuevo) { this.valorNuevo = valorNuevo; }
    public void setModulo(String modulo) { this.modulo = modulo; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Long getIdAuditoria() { return idAuditoria; }
    public Long getIdUsuario() { return idUsuario; }
    public String getUsuario() { return usuario; }
    public String getNombreCuenta() { return nombreCuenta; }
    public String getRolUsuario() { return rolUsuario; }
    public String getAccion() { return accion; }
    public String getEntidad() { return entidad; }
    public String getEntidadId() { return entidadId; }
    public String getValorAnterior() { return valorAnterior; }
    public String getValorNuevo() { return valorNuevo; }
    public String getModulo() { return modulo; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFecha() { return fecha; }
}
