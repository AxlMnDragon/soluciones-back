package com.tienda.inventario.controller;

import com.tienda.inventario.dto.ProveedorRequest;
import com.tienda.inventario.dto.ProveedorResponse;
import com.tienda.inventario.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {
    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @GetMapping
    @PreAuthorize("@permissionService.tienePermiso(authentication.name, 'PROVEEDORES')")
    public List<ProveedorResponse> listar() {
        return proveedorService.listar()
                .stream()
                .map(ProveedorResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.tienePermiso(authentication.name, 'PROVEEDORES')")
    public ProveedorResponse obtener(@PathVariable Long id) {
        return ProveedorResponse.fromEntity(proveedorService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ProveedorResponse crear(@Valid @RequestBody ProveedorRequest request) {
        return ProveedorResponse.fromEntity(proveedorService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ProveedorResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorRequest request) {
        return ProveedorResponse.fromEntity(proveedorService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Map<String, String> eliminar(@PathVariable Long id) {
        proveedorService.eliminar(id);
        return Map.of("message", "Proveedor eliminado correctamente");
    }
}