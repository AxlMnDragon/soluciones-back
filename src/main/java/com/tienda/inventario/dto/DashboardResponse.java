package com.tienda.inventario.dto;

import java.util.List;

public class DashboardResponse {
    public long totalProductos;
    public long totalCategorias;
    public long totalMarcas;
    public long totalProveedores;
    public long totalUsuarios;
    public long stockTotal;
    public int productosActivos;
    public int productosInactivos;
    public List<ProductoResponse> alertasStock;

    
    public long getTotalProductos() { return totalProductos; }
    public void setTotalProductos(long totalProductos) { this.totalProductos = totalProductos; }

    public long getTotalCategorias() { return totalCategorias; }
    public void setTotalCategorias(long totalCategorias) { this.totalCategorias = totalCategorias; }

    public long getTotalMarcas() { return totalMarcas; }
    public void setTotalMarcas(long totalMarcas) { this.totalMarcas = totalMarcas; }

    public long getTotalProveedores() { return totalProveedores; }
    public void setTotalProveedores(long totalProveedores) { this.totalProveedores = totalProveedores; }

    public long getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(long totalUsuarios) { this.totalUsuarios = totalUsuarios; }

    public long getStockTotal() { return stockTotal; }
    public void setStockTotal(long stockTotal) { this.stockTotal = stockTotal; }

    public int getProductosActivos() { return productosActivos; }
    public void setProductosActivos(int productosActivos) { this.productosActivos = productosActivos; }

    public int getProductosInactivos() { return productosInactivos; }
    public void setProductosInactivos(int productosInactivos) { this.productosInactivos = productosInactivos; }

    public List<ProductoResponse> getAlertasStock() { return alertasStock; }
    public void setAlertasStock(List<ProductoResponse> alertasStock) { this.alertasStock = alertasStock; }
}