package com.tienda.inventario.service;

import com.tienda.inventario.dto.DashboardResponse;
import com.tienda.inventario.dto.ProductoResponse;
import com.tienda.inventario.entity.Producto;
import com.tienda.inventario.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final ProveedorRepository proveedorRepository;
    private final UsuarioRepository usuarioRepository;

    public DashboardService(ProductoRepository productoRepository,
                            CategoriaRepository categoriaRepository,
                            MarcaRepository marcaRepository,
                            ProveedorRepository proveedorRepository,
                            UsuarioRepository usuarioRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.proveedorRepository = proveedorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public DashboardResponse obtener() {
        DashboardResponse d = new DashboardResponse();
        List<Producto> productos = productoRepository.findAll();

        d.totalProductos = productos.size();
        d.totalCategorias = categoriaRepository.count();
        d.totalMarcas = marcaRepository.count();
        d.totalProveedores = proveedorRepository.count();
        d.totalUsuarios = usuarioRepository.count();

        d.stockTotal = productos.stream()
                .mapToLong(p -> p.getStock() != null ? p.getStock() : 0)
                .sum();

        d.productosActivos = (int) productos.stream()
                .filter(p -> p.getEstado() != null && p.getEstado())
                .count();

        d.productosInactivos = (int) productos.stream()
                .filter(p -> p.getEstado() == null || !p.getEstado())
                .count();

        // Alertas de stock (productos con stock bajo o agotado)
        d.alertasStock = productos.stream()
                .filter(p -> {
                    int stock = p.getStock() != null ? p.getStock() : 0;
                    int min = p.getStockMinimo() != null ? p.getStockMinimo() : 0;
                    return stock == 0 || (stock > 0 && stock <= min);
                })
                .limit(8)
                .map(ProductoResponse::fromEntity)
                .collect(Collectors.toList());

        return d;
    }
}