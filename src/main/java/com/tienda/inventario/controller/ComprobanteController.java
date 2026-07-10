package com.tienda.inventario.controller;
import com.tienda.inventario.dto.ComprobanteRequest;
import com.tienda.inventario.dto.ComprobanteResponse;
import com.tienda.inventario.service.ComprobanteService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {
    private final ComprobanteService comprobanteService;
    public ComprobanteController(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }
    @GetMapping
    public List<ComprobanteResponse> listar() {
        return comprobanteService.listar().stream()
                .map(ComprobanteResponse::fromEntity)
                .collect(Collectors.toList());
    }
    @GetMapping("/{id}")
    public ComprobanteResponse obtener(@PathVariable Long id) {
        return ComprobanteResponse.fromEntity(comprobanteService.obtener(id));
    }
    @PostMapping
    public ComprobanteResponse crear(@Valid @RequestBody ComprobanteRequest request) {
        return ComprobanteResponse.fromEntity(comprobanteService.crear(request));
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Map<String, String> eliminar(@PathVariable Long id) {
        comprobanteService.eliminar(id);
        return Map.of("message", "Comprobante eliminado correctamente");
    }
    @GetMapping("/sugerir-numero")
    public Map<String, String> sugerirNumero(@RequestParam String tipoComprobante) {
        String numeroSugerido = comprobanteService.sugerirNumero(tipoComprobante);
        return Map.of("numero", numeroSugerido);
    }
}