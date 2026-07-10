package com.tienda.inventario.dto;
import com.tienda.inventario.entity.Movimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public class MovimientoResponse {
    private Long idMovimiento;
    private String comprobanteNumero;
    private Long idProducto;
    private String productoNombre;
    private String productoSku;
    private Long idAlmacen;
    private String almacenNombre;
    private String tipoMovimiento;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private Integer stockAnterior;
    private Integer stockNuevo;
    private LocalDateTime fecha;
    private String usuario;
    public static MovimientoResponse fromEntity(Movimiento movimiento) {
        MovimientoResponse response = new MovimientoResponse();
        response.idMovimiento = movimiento.getIdMovimiento();
        response.comprobanteNumero = movimiento.getComprobante() != null ? movimiento.getComprobante().getNumero() : null;
        response.idProducto = movimiento.getProducto() != null ? movimiento.getProducto().getIdProducto() : null;
        response.productoNombre = movimiento.getProducto() != null ? movimiento.getProducto().getNombreProducto() : null;
        response.productoSku = movimiento.getProducto() != null ? movimiento.getProducto().getSku() : null;
        response.idAlmacen = movimiento.getAlmacen() != null ? movimiento.getAlmacen().getIdAlmacen() : null;
        response.almacenNombre = movimiento.getAlmacen() != null ? movimiento.getAlmacen().getNombre() : null;
        response.tipoMovimiento = movimiento.getTipoMovimiento() != null ? movimiento.getTipoMovimiento().name() : null;
        response.cantidad = movimiento.getCantidad();
        response.precioUnitario = movimiento.getPrecioUnitario();
        response.stockAnterior = movimiento.getStockAnterior();
        response.stockNuevo = movimiento.getStockNuevo();
        response.fecha = movimiento.getFecha();
        response.usuario = movimiento.getUsuario() != null ? movimiento.getUsuario().getNombreUsuario() : null;
        return response;
    }
    public Long getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(Long idMovimiento) { this.idMovimiento = idMovimiento; }
    public String getComprobanteNumero() { return comprobanteNumero; }
    public void setComprobanteNumero(String comprobanteNumero) { this.comprobanteNumero = comprobanteNumero; }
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
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public Integer getStockAnterior() { return stockAnterior; }
    public void setStockAnterior(Integer stockAnterior) { this.stockAnterior = stockAnterior; }
    public Integer getStockNuevo() { return stockNuevo; }
    public void setStockNuevo(Integer stockNuevo) { this.stockNuevo = stockNuevo; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
}
