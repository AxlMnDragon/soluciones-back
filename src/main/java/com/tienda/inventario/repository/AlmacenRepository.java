package com.tienda.inventario.repository;

import com.tienda.inventario.entity.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlmacenRepository extends JpaRepository<Almacen, Long> {
    Optional<Almacen> findByNombreIgnoreCase(String nombre);
    List<Almacen> findByEstadoTrueOrderByNombreAsc();
}
