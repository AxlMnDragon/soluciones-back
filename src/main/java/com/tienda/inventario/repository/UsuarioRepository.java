package com.tienda.inventario.repository;

import com.tienda.inventario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    @Query("SELECT u FROM Usuario u " +
           "LEFT JOIN FETCH u.rol r " +
           "LEFT JOIN FETCH r.opciones " +
           "WHERE u.nombreUsuario = :nombre")
    Optional<Usuario> findByNombreUsuarioConOpciones(@Param("nombre") String nombre);

    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.rol ORDER BY u.idUsuario ASC")
    List<Usuario> findAllWithRol();
}
