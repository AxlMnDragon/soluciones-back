package com.tienda.inventario.repository;

import com.tienda.inventario.entity.Opcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OpcionRepository extends JpaRepository<Opcion, Long> {

    Optional<Opcion> findByCodigo(String codigo);

    @Query("""
        select o
        from Rol r
        join r.opciones o
        where r.idRol = :idRol
    """)
    List<Opcion> findByRolId(Long idRol);
}
