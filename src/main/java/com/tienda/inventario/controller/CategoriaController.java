package com.tienda.inventario.controller;

import com.tienda.inventario.dto.CategoriaRequest;
import com.tienda.inventario.dto.CategoriaResponse;
import com.tienda.inventario.service.CategoriaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return categoriaService.listar()
                .stream()
                .map(CategoriaResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public CategoriaResponse obtener(@PathVariable Long id) {
        return CategoriaResponse.fromEntity(categoriaService.obtener(id));
    }

    @PostMapping
    public CategoriaResponse crear(@RequestBody CategoriaRequest request) {
        return CategoriaResponse.fromEntity(categoriaService.crear(request));
    }

    @PutMapping("/{id}")
    public CategoriaResponse actualizar(@PathVariable Long id, @RequestBody CategoriaRequest request) {
        return CategoriaResponse.fromEntity(categoriaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        try {
            categoriaService.eliminar(id);
        } catch (DataIntegrityViolationException ex) {
            throw new RuntimeException("No puedes eliminar una categoria usada por productos");
        }
    }
}
