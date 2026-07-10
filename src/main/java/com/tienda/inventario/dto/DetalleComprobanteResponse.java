package com.tienda.inventario.dto;

import com.tienda.inventario.entity.DetalleComprobante;
import java.math.BigDecimal;

public class DetalleComprobanteResponse {

    private Long idDetalle;
    private Long idProducto;
    private String productoNombre;
    private String productoSku;
    private Long idAlmacen;
    private String almacenNombre;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotalSinIgv;
    private BigDecimal igv;
    private BigDecimal subtotal;

    public static DetalleComprobanteResponse fromEntity(DetalleComprobante detalle) {
        DetalleComprobanteResponse response = new DetalleComprobanteResponse();
        response.idDetalle = detalle.getIdDetalle();
        response.idProducto = detalle.getProducto().getIdProducto();
        response.productoNombre = detalle.getProducto().getNombreProducto();
        response.productoSku = detalle.getProducto().getSku();
        response.idAlmacen = detalle.getAlmacen() != null ? detalle.getAlmacen().getIdAlmacen() : null;
        response.almacenNombre = detalle.getAlmacen() != null ? detalle.getAlmacen().getNombre() : null;
        response.cantidad = detalle.getCantidad();
        response.precioUnitario = detalle.getPrecioUnitario();
        response.subtotalSinIgv = detalle.getSubtotalSinIgv();
        response.igv = detalle.getIgv();
        response.subtotal = detalle.getSubtotal();
        return response;
    }

    public Long getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Long idDetalle) { this.idDetalle = idDetalle; }
    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public String getProductoSku() { return productoSku; }
    public void setProductoSku(String productoSku) { this.productoSku = productoSku; }
    public Long getIdAlmacen() { return idAlmacen; }
    public void setIdAlmacen(Long idAlmacen) { this.idAlmacen = idAlmacen; }
    public String getAlmacenNombre() { return almacenNombre; }
    public void setAlmacenNombre(String almacenNombre) { this.almacenNombre = almacenNombre; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public BigDecimal getSubtotalSinIgv() { return subtotalSinIgv; }
    public void setSubtotalSinIgv(BigDecimal subtotalSinIgv) { this.subtotalSinIgv = subtotalSinIgv; }
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
