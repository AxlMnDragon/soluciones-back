package com.tienda.inventario.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public class ComprobanteRequest {

    @Pattern(regexp = "^[FB]\\d{3}-\\d{8}$", message = "El número debe tener el formato SUNAT: F001-00000001 o B001-00000001")
    private String numero;

    @NotNull(message = "La fecha de emisión es obligatoria")
    private LocalDate fechaEmision;

    private Long idProveedor;

    @NotNull(message = "El tipo de operación es obligatorio")
    private String tipoOperacion;

    @NotNull(message = "El tipo de comprobante es obligatorio")
    private String tipoComprobante;

    private String clienteNombre;

    private String clienteRuc;

    @Size(max = 500)
    private String observacion;

    @Valid
    @NotNull(message = "Debe tener al menos un detalle")
    private List<DetalleComprobanteRequest> detalles;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }

    public Long getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Long idProveedor) { this.idProveedor = idProveedor; }

    public String getTipoOperacion() { return tipoOperacion; }
    public void setTipoOperacion(String tipoOperacion) { this.tipoOperacion = tipoOperacion; }

    public String getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteRuc() { return clienteRuc; }
    public void setClienteRuc(String clienteRuc) { this.clienteRuc = clienteRuc; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public List<DetalleComprobanteRequest> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleComprobanteRequest> detalles) { this.detalles = detalles; }
}