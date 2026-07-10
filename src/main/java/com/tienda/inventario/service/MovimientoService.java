package com.tienda.inventario.service;
import com.tienda.inventario.entity.Movimiento;
import com.tienda.inventario.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class MovimientoService {
    private final MovimientoRepository movimientoRepository;
    public MovimientoService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }
    @Transactional(readOnly = true)
    public List<Movimiento> listar() {
        return movimientoRepository.findAllConDetalleOrderByFechaDesc();
    }
}