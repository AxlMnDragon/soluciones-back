package com.tienda.inventario.repository;
import com.tienda.inventario.entity.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    Optional<Comprobante> findByNumero(String numero);
    List<Comprobante> findAllByOrderByFechaRegistroDesc();
    @Query("SELECT DISTINCT c FROM Comprobante c " +
           "LEFT JOIN FETCH c.detalles " +
           "WHERE c.activo = true " +
           "ORDER BY c.fechaRegistro DESC")
    List<Comprobante> findAllActivosConDetallesOrderByFechaRegistroDesc();
    @Query("SELECT c FROM Comprobante c " +
           "LEFT JOIN FETCH c.detalles " +
           "WHERE c.idComprobante = :id")
    Optional<Comprobante> findByIdConDetalles(@Param("id") Long id);
}