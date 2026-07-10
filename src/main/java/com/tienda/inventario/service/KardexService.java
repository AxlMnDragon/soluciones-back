package com.tienda.inventario.service;

import com.tienda.inventario.dto.KardexResponse;
import com.tienda.inventario.entity.Movimiento;
import com.tienda.inventario.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class KardexService {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final MovimientoRepository movimientoRepository;

    public KardexService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public List<KardexResponse> listar(Long idProducto) {
        return movimientoRepository.findKardex(idProducto).stream()
                .map(KardexResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public byte[] exportarExcel(Long idProducto) {
        List<KardexResponse> filas = listar(idProducto);
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset=\"UTF-8\"></head><body>");
        html.append("<h2>Kardex de productos</h2>");
        html.append("<table border=\"1\">");
        html.append("<tr>")
                .append("<th>Fecha</th><th>Producto</th><th>SKU</th><th>Almacen</th><th>Operacion</th>")
                .append("<th>Comprobante</th><th>Entrada</th><th>Salida</th><th>Stock anterior</th>")
                .append("<th>Stock nuevo</th><th>Precio unitario</th><th>Valor movimiento</th><th>Usuario</th>")
                .append("</tr>");
        for (KardexResponse fila : filas) {
            html.append("<tr>")
                    .append(td(fecha(fila))).append(td(fila.getNombreProducto())).append(td(fila.getSku()))
                    .append(td(fila.getAlmacenNombre())).append(td(fila.getTipoOperacion()))
                    .append(td(fila.getComprobanteNumero())).append(td(fila.getEntrada()))
                    .append(td(fila.getSalida())).append(td(fila.getStockAnterior()))
                    .append(td(fila.getStockNuevo())).append(td(moneda(fila.getPrecioUnitario())))
                    .append(td(moneda(fila.getValorMovimiento()))).append(td(fila.getUsuario()))
                    .append("</tr>");
        }
        html.append("</table></body></html>");
        return html.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public byte[] exportarPdf(Long idProducto) {
        List<KardexResponse> filas = listar(idProducto);
        List<String> lineas = new ArrayList<>();
        lineas.add("KARDEX DE PRODUCTOS");
        lineas.add("Fecha            Producto                 SKU          Alm.       Op.     Ent Sal Stock Comprobante");
        lineas.add("---------------------------------------------------------------------------------------------------");
        for (KardexResponse fila : filas) {
            lineas.add(String.format(Locale.US, "%-16s %-24s %-12s %-10s %-7s %3d %3d %5d %-12s",
                    limitar(fecha(fila), 16),
                    limitar(fila.getNombreProducto(), 24),
                    limitar(fila.getSku(), 12),
                    limitar(fila.getAlmacenNombre(), 10),
                    limitar(fila.getTipoOperacion(), 7),
                    fila.getEntrada() != null ? fila.getEntrada() : 0,
                    fila.getSalida() != null ? fila.getSalida() : 0,
                    fila.getStockNuevo() != null ? fila.getStockNuevo() : 0,
                    limitar(fila.getComprobanteNumero(), 12)));
        }
        return crearPdfTexto(lineas);
    }

    private String td(Object valor) {
        return "<td>" + escapar(valor == null ? "" : valor.toString()) + "</td>";
    }

    private String escapar(String valor) {
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String fecha(KardexResponse fila) {
        return fila.getFecha() != null ? fila.getFecha().format(DATE_FORMAT) : "";
    }

    private String moneda(BigDecimal valor) {
        return valor != null ? valor.toPlainString() : "0.00";
    }

    private String limitar(String valor, int max) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replace('\n', ' ').replace('\r', ' ');
        return limpio.length() <= max ? limpio : limpio.substring(0, max - 1);
    }

    private byte[] crearPdfTexto(List<String> lineas) {
        StringBuilder contenido = new StringBuilder("BT\n/F1 9 Tf\n50 560 Td\n12 TL\n");
        for (String linea : lineas) {
            contenido.append("(").append(escaparPdf(linea)).append(") Tj\nT*\n");
        }
        contenido.append("ET");
        byte[] stream = contenido.toString().getBytes(StandardCharsets.ISO_8859_1);
        List<byte[]> objetos = List.of(
                "<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1),
                "<< /Type /Pages /Kids [3 0 R] /Count 1 >>".getBytes(StandardCharsets.ISO_8859_1),
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>".getBytes(StandardCharsets.ISO_8859_1),
                "<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>".getBytes(StandardCharsets.ISO_8859_1),
                ("<< /Length " + stream.length + " >>\nstream\n" + new String(stream, StandardCharsets.ISO_8859_1) + "\nendstream").getBytes(StandardCharsets.ISO_8859_1)
        );
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        escribir(pdf, "%PDF-1.4\n");
        List<Integer> offsets = new ArrayList<>();
        for (int i = 0; i < objetos.size(); i++) {
            offsets.add(pdf.size());
            escribir(pdf, (i + 1) + " 0 obj\n");
            escribir(pdf, new String(objetos.get(i), StandardCharsets.ISO_8859_1));
            escribir(pdf, "\nendobj\n");
        }
        int xref = pdf.size();
        escribir(pdf, "xref\n0 " + (objetos.size() + 1) + "\n0000000000 65535 f \n");
        for (Integer offset : offsets) {
            escribir(pdf, String.format(Locale.US, "%010d 00000 n \n", offset));
        }
        escribir(pdf, "trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF");
        return pdf.toByteArray();
    }

    private String escaparPdf(String valor) {
        return valor.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private void escribir(ByteArrayOutputStream out, String texto) {
        byte[] bytes = texto.getBytes(StandardCharsets.ISO_8859_1);
        out.write(bytes, 0, bytes.length);
    }
}
