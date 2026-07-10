package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Movimiento;
import com.tienda.inventario.entity.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class KardexResponse {
    private Long idMovimiento;
    private Long productoId;
    private String sku;
    private String nombreProducto;
    private Long almacenId;
    private String almacenNombre;
    private String tipoMovimiento;
    private Integer entrada;
    private Integer salida;
    private Integer stockAnterior;
    private Integer stockNuevo;
    private BigDecimal precioUnitario;
    private BigDecimal valorMovimiento;
    private String comprobanteNumero;
    private String tipoOperacion;
    private LocalDateTime fecha;
    private String usuario;
    private String motivo;

    public static KardexResponse fromEntity(Movimiento movimiento) {
        KardexResponse response = new KardexResponse();
        boolean esEntrada = TipoMovimiento.ENTRADA.equals(movimiento.getTipoMovimiento());
        response.idMovimiento = movimiento.getIdMovimiento();
        response.productoId = movimiento.getProducto() != null ? movimiento.getProducto().getIdProducto() : null;
        response.sku = movimiento.getProducto() != null ? movimiento.getProducto().getSku() : null;
        response.nombreProducto = movimiento.getProducto() != null ? movimiento.getProducto().getNombreProducto() : null;
        response.almacenId = movimiento.getAlmacen() != null ? movimiento.getAlmacen().getIdAlmacen() : null;
        response.almacenNombre = movimiento.getAlmacen() != null ? movimiento.getAlmacen().getNombre() : null;
        response.tipoMovimiento = movimiento.getTipoMovimiento() != null ? movimiento.getTipoMovimiento().name() : null;
        response.entrada = esEntrada ? movimiento.getCantidad() : 0;
        response.salida = esEntrada ? 0 : movimiento.getCantidad();
        response.stockAnterior = movimiento.getStockAnterior();
        response.stockNuevo = movimiento.getStockNuevo();
        response.precioUnitario = movimiento.getPrecioUnitario();
        response.valorMovimiento = movimiento.getPrecioUnitario() != null && movimiento.getCantidad() != null
                ? movimiento.getPrecioUnitario().multiply(BigDecimal.valueOf(movimiento.getCantidad()))
                : BigDecimal.ZERO;
        response.comprobanteNumero = movimiento.getComprobante() != null ? movimiento.getComprobante().getNumero() : null;
        response.tipoOperacion = movimiento.getComprobante() != null ? movimiento.getComprobante().getTipoOperacion() : null;
        response.fecha = movimiento.getFecha();
        response.usuario = movimiento.getUsuario() != null ? movimiento.getUsuario().getNombreUsuario() : null;
        response.motivo = (response.tipoOperacion != null ? response.tipoOperacion : response.tipoMovimiento)
                + (response.comprobanteNumero != null ? " - " + response.comprobanteNumero : "");
        return response;
    }

    public Long getIdMovimiento() { return idMovimiento; }
    public Long getProductoId() { return productoId; }
    public String getSku() { return sku; }
    public String getNombreProducto() { return nombreProducto; }
    public Long getAlmacenId() { return almacenId; }
    public String getAlmacenNombre() { return almacenNombre; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public Integer getEntrada() { return entrada; }
    public Integer getSalida() { return salida; }
    public Integer getStockAnterior() { return stockAnterior; }
    public Integer getStockNuevo() { return stockNuevo; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getValorMovimiento() { return valorMovimiento; }
    public String getComprobanteNumero() { return comprobanteNumero; }
    public String getTipoOperacion() { return tipoOperacion; }
    public LocalDateTime getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
    public String getMotivo() { return motivo; }
}
