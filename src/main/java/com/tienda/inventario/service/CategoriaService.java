package com.tienda.inventario.service;

import com.tienda.inventario.dto.CategoriaRequest;
import com.tienda.inventario.entity.Categoria;
import com.tienda.inventario.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria obtener(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria no existe"));
    }

    public Categoria crear(CategoriaRequest request) {
        validar(request);
        Categoria categoria = new Categoria();
        aplicarDatos(categoria, request);
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(Long id, CategoriaRequest request) {
        validar(request);
        Categoria categoria = obtener(id);
        aplicarDatos(categoria, request);
        return categoriaRepository.save(categoria);
    }

    public void eliminar(Long id) {
        categoriaRepository.delete(obtener(id));
    }

    private void aplicarDatos(Categoria categoria, CategoriaRequest request) {
        categoria.setNombre(request.getNombre().trim());
        categoria.setEstado(request.getEstado() != null ? request.getEstado() : true);
    }

    private void validar(CategoriaRequest request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new RuntimeException("El nombre de la categoria es obligatorio");
        }
    }
}
