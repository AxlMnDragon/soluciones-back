package com.tienda.inventario.dto;

import com.tienda.inventario.entity.Producto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductoResponse {
    private Long idProducto;
    private String sku;
    private String nombreProducto;
    private BigDecimal precioVenta;
    private BigDecimal precioCompra;
    private Integer stock;
    private Integer stockMinimo;
    private Integer stockMaximo;
    private String descripcion;
    private BigDecimal margen;
    private BigDecimal rentabilidad;
    private Boolean estado;
    private LocalDateTime fechaRegistro;
    private ProveedorResponse proveedor;
    private CategoriaResponse categoria;
    private MarcaResponse marca;
    private AlmacenResponse almacen;

    public ProductoResponse(Long idProducto, String sku, String nombreProducto, BigDecimal precioVenta,
                            BigDecimal precioCompra, Integer stock, Integer stockMinimo, Integer stockMaximo,
                            String descripcion, Boolean estado,
                            LocalDateTime fechaRegistro, ProveedorResponse proveedor,
                            CategoriaResponse categoria, MarcaResponse marca, AlmacenResponse almacen) {
        this.idProducto = idProducto;
        this.sku = sku;
        this.nombreProducto = nombreProducto;
        this.precioVenta = precioVenta;
        this.precioCompra = precioCompra;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.stockMaximo = stockMaximo;
        this.descripcion = descripcion;
        this.margen = precioVenta != null && precioCompra != null ? precioVenta.subtract(precioCompra) : BigDecimal.ZERO;
        this.rentabilidad = precioCompra != null && precioCompra.compareTo(BigDecimal.ZERO) > 0
                ? this.margen.multiply(BigDecimal.valueOf(100)).divide(precioCompra, 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
        this.proveedor = proveedor;
        this.categoria = categoria;
        this.marca = marca;
        this.almacen = almacen;
    }

    public static ProductoResponse fromEntity(Producto producto) {
        if (producto == null) return null;
        return new ProductoResponse(
                producto.getIdProducto(),
                producto.getSku(),
                producto.getNombreProducto(),
                producto.getPrecioVenta(),
                producto.getPrecioCompra(),
                producto.getStock(),
                producto.getStockMinimo(),
                producto.getStockMaximo(),
                producto.getDescripcion(),
                producto.getEstado(),
                producto.getFechaRegistro(),
                ProveedorResponse.fromEntity(producto.getProveedor()),
                CategoriaResponse.fromEntity(producto.getCategoria()),
                MarcaResponse.fromEntity(producto.getMarca()),
                AlmacenResponse.fromEntity(producto.getAlmacen())
        );
    }

    public Long getIdProducto() { return idProducto; }
    public String getSku() { return sku; }
    public String getNombreProducto() { return nombreProducto; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public BigDecimal getPrecioCompra() { return precioCompra; }
    public Integer getStock() { return stock; }
    public Integer getStockMinimo() { return stockMinimo; }
    public Integer getStockMaximo() { return stockMaximo; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getMargen() { return margen; }
    public BigDecimal getRentabilidad() { return rentabilidad; }
    public Boolean getEstado() { return estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public ProveedorResponse getProveedor() { return proveedor; }
    public CategoriaResponse getCategoria() { return categoria; }
    public MarcaResponse getMarca() { return marca; }
    public AlmacenResponse getAlmacen() { return almacen; }
}