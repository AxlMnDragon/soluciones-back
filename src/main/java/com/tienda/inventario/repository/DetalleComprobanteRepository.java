package com.tienda.inventario.repository;

import com.tienda.inventario.entity.DetalleComprobante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleComprobanteRepository extends JpaRepository<DetalleComprobante, Long> {
}