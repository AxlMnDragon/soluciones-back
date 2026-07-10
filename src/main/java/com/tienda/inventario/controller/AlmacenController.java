package com.tienda.inventario.controller;

import com.tienda.inventario.dto.AlmacenRequest;
import com.tienda.inventario.dto.AlmacenResponse;
import com.tienda.inventario.dto.ProductoResponse;
import com.tienda.inventario.service.AlmacenService;
import com.tienda.inventario.service.ProductoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/almacenes")
public class AlmacenController {

    private final AlmacenService almacenService;
    private final ProductoService productoService;

    public AlmacenController(AlmacenService almacenService, ProductoService productoService) {
        this.almacenService = almacenService;
        this.productoService = productoService;
    }

    @GetMapping
    @PreAuthorize("@permissionService.tienePermiso(authentication.name, 'ALMACENES')")
    public List<AlmacenResponse> listar() {
        return almacenService.listar().stream().map(AlmacenResponse::fromEntity).toList();
    }

    @GetMapping("/activos")
    @PreAuthorize("@permissionService.tienePermiso(authentication.name, 'ALMACENES') or @permissionService.tienePermiso(authentication.name, 'PRODUCTOS')")
    public List<AlmacenResponse> listarActivos() {
        return almacenService.listarActivos().stream().map(AlmacenResponse::fromEntity).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.tienePermiso(authentication.name, 'ALMACENES')")
    public AlmacenResponse obtener(@PathVariable Long id) {
        return AlmacenResponse.fromEntity(almacenService.obtener(id));
    }

    @GetMapping("/{id}/productos")
    @PreAuthorize("@permissionService.tienePermiso(authentication.name, 'ALMACENES')")
    public List<ProductoResponse> productos(@PathVariable Long id) {
        return productoService.listarPorAlmacen(id).stream().map(ProductoResponse::fromEntity).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public AlmacenResponse crear(@RequestBody AlmacenRequest request) {
        return AlmacenResponse.fromEntity(almacenService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public AlmacenResponse actualizar(@PathVariable Long id, @RequestBody AlmacenRequest request) {
        return AlmacenResponse.fromEntity(almacenService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) {
        almacenService.eliminar(id);
    }
}
