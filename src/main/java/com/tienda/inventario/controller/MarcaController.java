package com.tienda.inventario.controller;

import com.tienda.inventario.dto.MarcaRequest;
import com.tienda.inventario.dto.MarcaResponse;
import com.tienda.inventario.service.MarcaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marcas")
public class MarcaController {

    private final MarcaService marcaService;

    public MarcaController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @GetMapping
    public List<MarcaResponse> listar() {
        return marcaService.listar().stream().map(MarcaResponse::fromEntity).toList();
    }

    @PostMapping
    public MarcaResponse crear(@RequestBody MarcaRequest request) {
        return MarcaResponse.fromEntity(marcaService.crear(request));
    }

    @PutMapping("/{id}")
    public MarcaResponse actualizar(@PathVariable Long id, @RequestBody MarcaRequest request) {
        return MarcaResponse.fromEntity(marcaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        marcaService.eliminar(id);
    }
}
