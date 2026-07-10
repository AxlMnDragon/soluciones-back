package com.tienda.inventario.controller;
import com.tienda.inventario.dto.MovimientoResponse;
import com.tienda.inventario.service.MovimientoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {
    private final MovimientoService movimientoService;
    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }
    @GetMapping
    public List<MovimientoResponse> listar() {
        return movimientoService.listar().stream()
                .map(MovimientoResponse::fromEntity)
                .collect(Collectors.toList());
    }
}