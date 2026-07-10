package com.tienda.inventario.repository;
import com.tienda.inventario.entity.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @EntityGraph(attributePaths = {"proveedor", "categoria", "marca", "almacen"})
    List<Producto> findAll();

    @EntityGraph(attributePaths = {"proveedor", "categoria", "marca", "almacen"})
    Optional<Producto> findById(Long id);

    @EntityGraph(attributePaths = {"proveedor", "categoria", "marca", "almacen"})
    List<Producto> findByEstadoTrue();

    Optional<Producto> findBySku(String sku);
    boolean existsByAlmacenIdAlmacen(Long idAlmacen);

    @EntityGraph(attributePaths = {"proveedor", "categoria", "marca", "almacen"})
    List<Producto> findAllByAlmacenIdAlmacen(Long idAlmacen);
}