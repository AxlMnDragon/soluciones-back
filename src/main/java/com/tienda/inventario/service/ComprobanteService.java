package com.tienda.inventario.service;
import com.tienda.inventario.dto.ComprobanteRequest;
import com.tienda.inventario.dto.DetalleComprobanteRequest;
import com.tienda.inventario.entity.Almacen;
import com.tienda.inventario.entity.Comprobante;
import com.tienda.inventario.entity.DetalleComprobante;
import com.tienda.inventario.entity.Movimiento;
import com.tienda.inventario.entity.Producto;
import com.tienda.inventario.entity.Proveedor;
import com.tienda.inventario.entity.TipoMovimiento;
import com.tienda.inventario.entity.Usuario;
import com.tienda.inventario.exception.BusinessException;
import com.tienda.inventario.repository.ComprobanteRepository;
import com.tienda.inventario.repository.DetalleComprobanteRepository;
import com.tienda.inventario.repository.AlmacenRepository;
import com.tienda.inventario.repository.MovimientoRepository;
import com.tienda.inventario.repository.ProductoRepository;
import com.tienda.inventario.util.RucValidator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
@Service
public class ComprobanteService {
    private final ComprobanteRepository comprobanteRepository;
    private final DetalleComprobanteRepository detalleComprobanteRepository;
    private final MovimientoRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final AlmacenRepository almacenRepository;
    private final UsuarioService usuarioService;
    private final AuditoriaService auditoriaService;
    public ComprobanteService(ComprobanteRepository comprobanteRepository,
                              DetalleComprobanteRepository detalleComprobanteRepository,
                              MovimientoRepository movimientoRepository,
                              ProductoRepository productoRepository,
                              AlmacenRepository almacenRepository,
                              UsuarioService usuarioService,
                              AuditoriaService auditoriaService) {
        this.comprobanteRepository = comprobanteRepository;
        this.detalleComprobanteRepository = detalleComprobanteRepository;
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.almacenRepository = almacenRepository;
        this.usuarioService = usuarioService;
        this.auditoriaService = auditoriaService;
    }
    @Transactional(readOnly = true)
    public List<Comprobante> listar() {
        return comprobanteRepository.findAllActivosConDetallesOrderByFechaRegistroDesc();
    }
    @Transactional(readOnly = true)
    public Comprobante obtener(Long id) {
        return comprobanteRepository.findByIdConDetalles(id)
                .orElseThrow(() -> new BusinessException("Comprobante no encontrado"));
    }
    @Transactional
    public void eliminar(Long id) {
        Comprobante comprobante = comprobanteRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Comprobante no encontrado"));
        if (Boolean.FALSE.equals(comprobante.getActivo())) {
            throw new BusinessException("El comprobante ya se encuentra eliminado");
        }
        comprobante.setActivo(false);
        comprobanteRepository.save(comprobante);
        auditoriaService.registrar(
                obtenerNombreUsuario(),
                "ELIMINAR_COMPROBANTE",
                "comprobantes",
                comprobante.getIdComprobante().toString(),
                null,
                null,
                "COMPROBANTES",
                "Comprobante " + comprobante.getNumero() + " eliminado (ocultado del sistema, se conserva en la BD)"
        );
    }
    @Transactional
    public Comprobante crear(ComprobanteRequest request) {
        String tipoOperacion = request.getTipoOperacion();
        String numero = request.getNumero();
        if (numero == null || numero.isBlank()) {
            throw new BusinessException("El número de comprobante es obligatorio");
        }
        String patron = "^[FB]\\d{3}-\\d{8}$";
        if (!numero.matches(patron)) {
            throw new BusinessException("El número debe tener el formato SUNAT: F001-00000001 o B001-00000001");
        }
        if (comprobanteRepository.findByNumero(numero).isPresent()) {
            throw new BusinessException("Ya existe un comprobante con el número " + numero);
        }
        if (tipoOperacion.equals("COMPRA")) {
            if (request.getIdProveedor() == null) {
                throw new BusinessException("Debe seleccionar un proveedor para la compra");
            }
            Proveedor proveedor = usuarioService.obtenerProveedor(request.getIdProveedor());
            if (proveedor.getEstado() == null || !proveedor.getEstado()) {
                throw new BusinessException("El proveedor no está activo");
            }
        } else if (tipoOperacion.equals("VENTA")) {
            if (request.getClienteNombre() == null || request.getClienteNombre().isBlank()) {
                throw new BusinessException("Debe ingresar el nombre del cliente");
            }
            if ("FACTURA".equalsIgnoreCase(request.getTipoComprobante())) {
                if (request.getClienteRuc() == null || request.getClienteRuc().isBlank()) {
                    throw new BusinessException("Para Factura de Venta, el RUC del cliente es obligatorio");
                }
                if (!RucValidator.validarRuc(request.getClienteRuc().trim())) {
                    throw new BusinessException("RUC incorrecto. Debe tener 11 dígitos, comenzar con 10, 15, 17 o 20 (según SUNAT), y su dígito verificador debe ser correcto (Módulo 11). Ejemplo válido: 10123123129");
                }
            }
        } else {
            throw new BusinessException("Tipo de operación no válido");
        }
        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new BusinessException("Debe agregar al menos un producto");
        }
        Comprobante comprobante = new Comprobante();
        comprobante.setNumero(numero);
        comprobante.setFechaEmision(request.getFechaEmision());
        comprobante.setTipoOperacion(tipoOperacion);
        comprobante.setTipoComprobante(request.getTipoComprobante());
        comprobante.setObservacion(request.getObservacion());
        comprobante.setUsuario(usuarioActual());
        comprobante.setTotal(BigDecimal.ZERO);
        if (tipoOperacion.equals("COMPRA")) {
            Proveedor proveedor = usuarioService.obtenerProveedor(request.getIdProveedor());
            comprobante.setProveedor(proveedor);
            comprobante.setProveedorRuc(proveedor.getRuc());
            comprobante.setProveedorNombre(proveedor.getNombreProveedor());
            comprobante.setClienteNombre(null);
            comprobante.setClienteRuc(null);
        } else {
            comprobante.setProveedor(null);
            comprobante.setProveedorRuc(null);
            comprobante.setProveedorNombre(null);
            comprobante.setClienteNombre(request.getClienteNombre().trim());
            if (request.getClienteRuc() != null && !request.getClienteRuc().isBlank()) {
                comprobante.setClienteRuc(request.getClienteRuc().trim());
            }
        }
        Comprobante guardado = comprobanteRepository.save(comprobante);
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleComprobanteRequest detalleReq : request.getDetalles()) {
            Producto producto = productoRepository.findById(detalleReq.getIdProducto())
                    .orElseThrow(() -> new BusinessException("Producto no encontrado"));
            if (producto.getEstado() == null || !producto.getEstado()) {
                throw new BusinessException("El producto " + producto.getNombreProducto() + " no está activo");
            }
            if (detalleReq.getCantidad() == null || detalleReq.getCantidad() <= 0) {
                throw new BusinessException("La cantidad debe ser mayor a 0");
            }
            if (detalleReq.getPrecioUnitario() == null || detalleReq.getPrecioUnitario().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("El precio unitario debe ser mayor a 0");
            }
            int stockActual = producto.getStock() != null ? producto.getStock() : 0;
            if (tipoOperacion.equals("VENTA") && detalleReq.getCantidad() > stockActual) {
                throw new BusinessException("Stock insuficiente para " + producto.getNombreProducto() +
                        ". Disponible: " + stockActual + ", solicitado: " + detalleReq.getCantidad());
            }
            Almacen almacenMovimiento = resolverAlmacenMovimiento(tipoOperacion, detalleReq, producto);
            BigDecimal subtotalSinIgv;
            BigDecimal igv;
            BigDecimal totalConIgv;
            if (tipoOperacion.equals("VENTA")) {
                totalConIgv = detalleReq.getPrecioUnitario().multiply(BigDecimal.valueOf(detalleReq.getCantidad()));
                subtotalSinIgv = totalConIgv.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
                igv = totalConIgv.subtract(subtotalSinIgv);
            } else {
                subtotalSinIgv = detalleReq.getPrecioUnitario().multiply(BigDecimal.valueOf(detalleReq.getCantidad()));
                igv = subtotalSinIgv.multiply(new BigDecimal("0.18"));
                totalConIgv = subtotalSinIgv.add(igv);
            }
            DetalleComprobante detalle = new DetalleComprobante();
            detalle.setComprobante(guardado);
            detalle.setProducto(producto);
            detalle.setAlmacen(almacenMovimiento);
            detalle.setCantidad(detalleReq.getCantidad());
            detalle.setPrecioUnitario(detalleReq.getPrecioUnitario());
            detalle.setSubtotalSinIgv(subtotalSinIgv);
            detalle.setIgv(igv);
            detalle.setSubtotal(totalConIgv);
            detalleComprobanteRepository.save(detalle);
            total = total.add(totalConIgv);
            int stockNuevo;
            if (tipoOperacion.equals("COMPRA")) {
                stockNuevo = stockActual + detalleReq.getCantidad();
            } else {
                stockNuevo = stockActual - detalleReq.getCantidad();
            }
            Movimiento movimiento = new Movimiento();
            movimiento.setComprobante(guardado);
            movimiento.setProducto(producto);
            movimiento.setAlmacen(almacenMovimiento);
            movimiento.setTipoMovimiento(tipoOperacion.equals("COMPRA") ? TipoMovimiento.ENTRADA : TipoMovimiento.SALIDA);
            movimiento.setCantidad(detalleReq.getCantidad());
            movimiento.setPrecioUnitario(detalleReq.getPrecioUnitario());
            movimiento.setStockAnterior(stockActual);
            movimiento.setStockNuevo(stockNuevo);
            movimiento.setUsuario(usuarioActual());
            movimientoRepository.save(movimiento);
            producto.setStock(stockNuevo);
            if (tipoOperacion.equals("COMPRA")) {
                producto.setAlmacen(almacenMovimiento);
            }
            productoRepository.save(producto);
        }
        guardado.setTotal(total);
        comprobanteRepository.save(guardado);
        auditoriaService.registrar(
                obtenerNombreUsuario(),
                "CREAR_COMPROBANTE",
                "comprobantes",
                guardado.getIdComprobante().toString(),
                null,
                "{\"numero\":\"" + guardado.getNumero() + "\",\"operacion\":\"" + guardado.getTipoOperacion() + "\",\"total\":" + guardado.getTotal() + "}",
                "COMPROBANTES",
                "Comprobante " + guardado.getNumero() + " creado"
        );
        return guardado;
    }
    @Transactional(readOnly = true)
    public String sugerirNumero(String tipoComprobante) {
        String prefijo = "FACTURA".equalsIgnoreCase(tipoComprobante) ? "F001" : "B001";
        List<Comprobante> todos = comprobanteRepository.findAllByOrderByFechaRegistroDesc();
        int maxCorrelativo = 0;
        for (Comprobante c : todos) {
            String numero = c.getNumero();
            if (numero != null && numero.startsWith(prefijo)) {
                try {
                    String parte = numero.substring(prefijo.length() + 1);
                    int correlativo = Integer.parseInt(parte);
                    if (correlativo > maxCorrelativo) {
                        maxCorrelativo = correlativo;
                    }
                } catch (Exception ignored) {}
            }
        }
        int siguiente = maxCorrelativo + 1;
        return prefijo + "-" + String.format("%08d", siguiente);
    }

    private Almacen resolverAlmacenMovimiento(String tipoOperacion, DetalleComprobanteRequest detalleReq, Producto producto) {
        if (tipoOperacion.equals("COMPRA")) {
            if (detalleReq.getIdAlmacen() == null) {
                throw new BusinessException("Debe seleccionar el almacen para " + producto.getNombreProducto());
            }
            Almacen almacen = almacenRepository.findById(detalleReq.getIdAlmacen())
                    .orElseThrow(() -> new BusinessException("Almacen no encontrado"));
            if (almacen.getEstado() == null || !almacen.getEstado()) {
                throw new BusinessException("El almacen seleccionado no esta activo");
            }
            return almacen;
        }
        if (producto.getAlmacen() == null) {
            throw new BusinessException("El producto " + producto.getNombreProducto() + " no tiene almacen asignado");
        }
        return producto.getAlmacen();
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return null;
        }
        return usuarioService.obtenerPorNombreUsuario(auth.getName());
    }
    private String obtenerNombreUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "sistema";
    }
}
