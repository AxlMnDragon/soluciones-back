package com.tienda.inventario.controller;

import com.tienda.inventario.dto.KardexResponse;
import com.tienda.inventario.service.KardexService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/kardex")
public class KardexController {
    private final KardexService kardexService;

    public KardexController(KardexService kardexService) {
        this.kardexService = kardexService;
    }

    @GetMapping
    public List<KardexResponse> listar(@RequestParam(required = false) Long idProducto) {
        return kardexService.listar(idProducto);
    }

    @GetMapping("/exportar/{formato}")
    public ResponseEntity<byte[]> exportar(@PathVariable String formato,
                                           @RequestParam(required = false) Long idProducto) {
        boolean pdf = "pdf".equalsIgnoreCase(formato);
        byte[] contenido = pdf ? kardexService.exportarPdf(idProducto) : kardexService.exportarExcel(idProducto);
        String extension = pdf ? "pdf" : "xls";
        MediaType mediaType = pdf ? MediaType.APPLICATION_PDF : MediaType.parseMediaType("application/vnd.ms-excel");
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("kardex." + extension).build().toString())
                .body(contenido);
    }
}
