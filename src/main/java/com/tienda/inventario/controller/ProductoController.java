package com.tienda.inventario.controller;

import com.tienda.inventario.dto.ProductoRequest;
import com.tienda.inventario.dto.ProductoResponse;
import com.tienda.inventario.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return productoService.listar()
                .stream()
                .map(ProductoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/activos")
    public List<ProductoResponse> listarActivos() {
        return productoService.listarActivos()
                .stream()
                .map(ProductoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return ProductoResponse.fromEntity(productoService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('ALMACENERO')")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return ProductoResponse.fromEntity(productoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('ALMACENERO')")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return ProductoResponse.fromEntity(productoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Map<String, String> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return Map.of("message", "Producto eliminado correctamente");
    }
}