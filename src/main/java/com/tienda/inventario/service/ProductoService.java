package com.tienda.inventario.service;

import com.tienda.inventario.dto.ProductoRequest;
import com.tienda.inventario.audit.AuditContext;
import com.tienda.inventario.audit.AuditData;
import com.tienda.inventario.audit.Auditable;
import com.tienda.inventario.entity.*;
import com.tienda.inventario.exception.BusinessException;
import com.tienda.inventario.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoService {
    public static final int STOCK_MAXIMO_SISTEMA = 999;
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final AlmacenRepository almacenRepository;

    public ProductoService(ProductoRepository productoRepository,
                           ProveedorRepository proveedorRepository,
                           CategoriaRepository categoriaRepository,
                           MarcaRepository marcaRepository,
                           AlmacenRepository almacenRepository) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.almacenRepository = almacenRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public List<Producto> listarActivos() {
        return productoRepository.findByEstadoTrue();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Producto no existe"));
    }

    public List<Producto> listarPorAlmacen(Long idAlmacen) {
        if (!almacenRepository.existsById(idAlmacen)) {
            throw new BusinessException("Almacen no existe");
        }
        return productoRepository.findAllByAlmacenIdAlmacen(idAlmacen);
    }

    @Auditable(accion = "CREAR_PRODUCTO", entidad = "productos", modulo = "PRODUCTOS", descripcion = "Producto creado")
    @Transactional
    public Producto crear(ProductoRequest request) {
        validar(request);
        validarRelacionesActivas(request);
        Producto producto = new Producto();
        aplicarDatos(producto, request);
        Producto guardado = productoRepository.save(producto);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdProducto().toString());
        audit.setValorNuevo(serializar(guardado));
        audit.setDescripcion("Producto " + guardado.getNombreProducto() + " creado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ACTUALIZAR_PRODUCTO", entidad = "productos", modulo = "PRODUCTOS", descripcion = "Producto actualizado")
    @Transactional
    public Producto actualizar(Long id, ProductoRequest request) {
        validar(request);
        validarRelacionesActivas(request);
        Producto producto = obtener(id);
        String anterior = serializar(producto);
        aplicarDatos(producto, request);
        Producto guardado = productoRepository.save(producto);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdProducto().toString());
        audit.setValorAnterior(anterior);
        audit.setValorNuevo(serializar(guardado));
        audit.setDescripcion("Producto " + guardado.getNombreProducto() + " actualizado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ELIMINAR_PRODUCTO", entidad = "productos", modulo = "PRODUCTOS", descripcion = "Producto eliminado")
    @Transactional
    public void eliminar(Long id) {
        Producto producto = obtener(id);
        AuditData audit = new AuditData();
        audit.setEntidadId(producto.getIdProducto().toString());
        audit.setValorAnterior(serializar(producto));
        audit.setDescripcion("Producto " + producto.getNombreProducto() + " eliminado");
        AuditContext.set(audit);
        productoRepository.delete(producto);
    }

    private void aplicarDatos(Producto producto, ProductoRequest request) {
        Proveedor proveedor = proveedorRepository.findById(request.getIdProveedor())
                .orElseThrow(() -> new BusinessException("Proveedor no existe"));
        Categoria categoria = categoriaRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new BusinessException("Categoria no existe"));
        Marca marca = marcaRepository.findById(request.getIdMarca())
                .orElseThrow(() -> new BusinessException("Marca no existe"));
        Almacen almacen = almacenRepository.findById(request.getIdAlmacen())
                .orElseThrow(() -> new BusinessException("Almacen no existe"));
        if (producto.getSku() == null || producto.getSku().isBlank()) {
            producto.setSku(generarSku(categoria, marca));
        }
        producto.setNombreProducto(request.getNombreProducto().trim());
        producto.setPrecioVenta(request.getPrecioVenta());
        producto.setPrecioCompra(request.getPrecioCompra());
        producto.setStock(request.getStock());
        producto.setStockMinimo(request.getStockMinimo());
        producto.setStockMaximo(request.getStockMaximo());
        producto.setDescripcion(limpiar(request.getDescripcion()));
        producto.setEstado(request.getEstado() != null ? request.getEstado() : true);
        producto.setProveedor(proveedor);
        producto.setCategoria(categoria);
        producto.setMarca(marca);
        producto.setAlmacen(almacen);
    }

    private void validar(ProductoRequest request) {
        if (request.getNombreProducto() == null || request.getNombreProducto().isBlank()) {
            throw new BusinessException("El nombre del producto es obligatorio");
        }
        if (request.getPrecioCompra() == null || request.getPrecioCompra().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El precio de compra debe ser mayor a 0");
        }
        if (request.getPrecioVenta() == null || request.getPrecioVenta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El precio de venta debe ser mayor a 0");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new BusinessException("El stock no puede ser negativo");
        }
        if (request.getStockMinimo() == null || request.getStockMinimo() < 0) {
            throw new BusinessException("El stock mínimo no puede ser negativo");
        }
        if (request.getStockMaximo() == null || request.getStockMaximo() < 0) {
            throw new BusinessException("El stock máximo no puede ser negativo");
        }
        if (request.getStockMaximo() > STOCK_MAXIMO_SISTEMA) {
            throw new BusinessException("El stock máximo no puede superar " + STOCK_MAXIMO_SISTEMA);
        }
        if (request.getStockMinimo() > request.getStockMaximo()) {
            throw new BusinessException("El stock mínimo no puede ser mayor al stock máximo");
        }
        if (request.getStock() > request.getStockMaximo()) {
            throw new BusinessException("El stock no puede superar el stock máximo");
        }
        if (request.getIdProveedor() == null || request.getIdCategoria() == null
                || request.getIdMarca() == null || request.getIdAlmacen() == null) {
            throw new BusinessException("Debe seleccionar proveedor, categoría, marca y almacén");
        }
    }

    private void validarRelacionesActivas(ProductoRequest request) {
        proveedorRepository.findById(request.getIdProveedor())
                .filter(p -> p.getEstado() != null && p.getEstado())
                .orElseThrow(() -> new BusinessException("El proveedor seleccionado no está activo"));
        categoriaRepository.findById(request.getIdCategoria())
                .filter(c -> c.getEstado() != null && c.getEstado())
                .orElseThrow(() -> new BusinessException("La categoría seleccionada no está activa"));
        marcaRepository.findById(request.getIdMarca())
                .filter(m -> m.getEstado() != null && m.getEstado())
                .orElseThrow(() -> new BusinessException("La marca seleccionada no está activa"));
        almacenRepository.findById(request.getIdAlmacen())
                .filter(a -> a.getEstado() != null && a.getEstado())
                .orElseThrow(() -> new BusinessException("El almacén seleccionado no está activo"));
    }

    private String generarSku(Categoria categoria, Marca marca) {
        String cat = codigo(categoria.getNombre(), "PRO");
        String mar = codigo(marca.getNombre(), "MAR");
        String prefijo = cat + "-" + mar + "-";
        long secuencia = productoRepository.count() + 1;
        String sku;
        do {
            sku = prefijo + String.format("%04d", secuencia++);
        } while (productoRepository.findBySku(sku).isPresent());
        return sku;
    }

    private String codigo(String valor, String fallback) {
        if (valor == null || valor.isBlank()) return fallback;
        String limpio = valor.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (limpio.length() >= 3) return limpio.substring(0, 3);
        return (limpio + fallback).substring(0, 3);
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private String serializar(Producto producto) {
        return "{\"idProducto\":" + producto.getIdProducto()
                + ",\"sku\":\"" + producto.getSku()
                + "\",\"nombreProducto\":\"" + producto.getNombreProducto()
                + "\",\"stock\":" + producto.getStock()
                + ",\"almacenId\":" + (producto.getAlmacen() != null ? producto.getAlmacen().getIdAlmacen() : null)
                + ",\"estado\":" + producto.getEstado() + "}";
    }
}