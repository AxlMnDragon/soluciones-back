package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Comprobante;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ComprobanteResponse {

    private Long idComprobante;
    private String numero;
    private LocalDate fechaEmision;
    private Long idProveedor;
    private String proveedorRuc;
    private String proveedorNombre;
    private String tipoOperacion;
    private String tipoComprobante;
    private String clienteNombre;
    private String clienteRuc;
    private BigDecimal total;
    private String observacion;
    private Boolean activo;
    private String usuario;
    private LocalDateTime fechaRegistro;
    private List<DetalleComprobanteResponse> detalles;

    public static ComprobanteResponse fromEntity(Comprobante comprobante) {
        ComprobanteResponse response = new ComprobanteResponse();
        response.idComprobante = comprobante.getIdComprobante();
        response.numero = comprobante.getNumero();
        response.fechaEmision = comprobante.getFechaEmision();
        if (comprobante.getProveedor() != null) {
            response.idProveedor = comprobante.getProveedor().getIdProveedor();
            response.proveedorRuc = comprobante.getProveedorRuc();
            response.proveedorNombre = comprobante.getProveedorNombre();
        }
        response.tipoOperacion = comprobante.getTipoOperacion();
        response.tipoComprobante = comprobante.getTipoComprobante();
        response.clienteNombre = comprobante.getClienteNombre();
        response.clienteRuc = comprobante.getClienteRuc();
        response.total = comprobante.getTotal();
        response.observacion = comprobante.getObservacion();
        response.activo = comprobante.getActivo();
        response.usuario = comprobante.getUsuario() != null ? comprobante.getUsuario().getNombreUsuario() : null;
        response.fechaRegistro = comprobante.getFechaRegistro();
        response.detalles = comprobante.getDetalles().stream()
                .map(DetalleComprobanteResponse::fromEntity)
                .collect(Collectors.toList());
        return response;
    }

    public Long getIdComprobante() { return idComprobante; }
    public void setIdComprobante(Long idComprobante) { this.idComprobante = idComprobante; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public Long getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Long idProveedor) { this.idProveedor = idProveedor; }
    public String getProveedorRuc() { return proveedorRuc; }
    public void setProveedorRuc(String proveedorRuc) { this.proveedorRuc = proveedorRuc; }
    public String getProveedorNombre() { return proveedorNombre; }
    public void setProveedorNombre(String proveedorNombre) { this.proveedorNombre = proveedorNombre; }
    public String getTipoOperacion() { return tipoOperacion; }
    public void setTipoOperacion(String tipoOperacion) { this.tipoOperacion = tipoOperacion; }
    public String getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public String getClienteRuc() { return clienteRuc; }
    public void setClienteRuc(String clienteRuc) { this.clienteRuc = clienteRuc; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public List<DetalleComprobanteResponse> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleComprobanteResponse> detalles) { this.detalles = detalles; }
}