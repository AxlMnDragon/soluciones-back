package com.tienda.inventario.repository;
import com.tienda.inventario.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    @Query("SELECT m FROM Movimiento m WHERE m.comprobante.idComprobante = :idComprobante ORDER BY m.fecha DESC")
    List<Movimiento> findByComprobanteIdOrderByFechaDesc(@Param("idComprobante") Long idComprobante);
    List<Movimiento> findAllByOrderByFechaDesc();
    @Query("SELECT m FROM Movimiento m " +
           "JOIN FETCH m.producto p " +
           "JOIN FETCH m.comprobante c " +
           "LEFT JOIN FETCH m.almacen a " +
           "LEFT JOIN FETCH m.usuario u " +
           "ORDER BY m.fecha DESC")
    List<Movimiento> findAllConDetalleOrderByFechaDesc();

    @Query("SELECT m FROM Movimiento m " +
           "JOIN FETCH m.producto p " +
           "JOIN FETCH m.comprobante c " +
           "LEFT JOIN FETCH m.almacen a " +
           "LEFT JOIN FETCH m.usuario u " +
           "WHERE (:idProducto IS NULL OR p.idProducto = :idProducto) " +
           "ORDER BY p.nombreProducto ASC, m.fecha ASC, m.idMovimiento ASC")
    List<Movimiento> findKardex(@Param("idProducto") Long idProducto);
}
