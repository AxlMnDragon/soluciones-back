package com.tienda.inventario.service;

import com.tienda.inventario.dto.MarcaRequest;
import com.tienda.inventario.entity.Marca;
import com.tienda.inventario.exception.BusinessException;
import com.tienda.inventario.repository.MarcaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarcaService {

    private final MarcaRepository marcaRepository;

    public MarcaService(MarcaRepository marcaRepository) {
        this.marcaRepository = marcaRepository;
    }

    public List<Marca> listar() {
        return marcaRepository.findAll();
    }

    public Marca obtener(Long id) {
        return marcaRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Marca no existe"));
    }

    public Marca crear(MarcaRequest request) {
        validar(request);
        if (marcaRepository.existsByNombreIgnoreCase(request.getNombre().trim())) {
            throw new BusinessException("La marca ya esta registrada");
        }
        Marca marca = new Marca();
        aplicar(marca, request);
        return marcaRepository.save(marca);
    }

    public Marca actualizar(Long id, MarcaRequest request) {
        validar(request);
        Marca marca = obtener(id);
        marcaRepository.findByNombreIgnoreCase(request.getNombre().trim())
                .filter(m -> !m.getIdMarca().equals(id))
                .ifPresent(m -> { throw new BusinessException("La marca ya esta registrada"); });
        aplicar(marca, request);
        return marcaRepository.save(marca);
    }

    public void eliminar(Long id) {
        marcaRepository.delete(obtener(id));
    }

    private void aplicar(Marca marca, MarcaRequest request) {
        marca.setNombre(request.getNombre().trim());
        marca.setEstado(request.getEstado() != null ? request.getEstado() : true);
    }

    private void validar(MarcaRequest request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new BusinessException("Registro inválido, completar campos");
        }
    }
}
