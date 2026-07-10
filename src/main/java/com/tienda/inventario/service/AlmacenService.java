package com.tienda.inventario.service;

import com.tienda.inventario.dto.AlmacenRequest;
import com.tienda.inventario.audit.AuditContext;
import com.tienda.inventario.audit.AuditData;
import com.tienda.inventario.audit.Auditable;
import com.tienda.inventario.entity.Almacen;
import com.tienda.inventario.exception.BusinessException;
import com.tienda.inventario.repository.AlmacenRepository;
import com.tienda.inventario.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlmacenService {

    private final AlmacenRepository almacenRepository;
    private final ProductoRepository productoRepository;

    public AlmacenService(AlmacenRepository almacenRepository, ProductoRepository productoRepository) {
        this.almacenRepository = almacenRepository;
        this.productoRepository = productoRepository;
    }

    public List<Almacen> listar() {
        return almacenRepository.findAll();
    }

    public List<Almacen> listarActivos() {
        return almacenRepository.findByEstadoTrueOrderByNombreAsc();
    }

    public Almacen obtener(Long id) {
        return almacenRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Almacen no existe"));
    }

    @Auditable(accion = "CREAR_ALMACEN", entidad = "almacenes", modulo = "ALMACENES", descripcion = "Almacen creado")
    public Almacen crear(AlmacenRequest request) {
        validar(request, null);
        Almacen almacen = new Almacen();
        aplicarDatos(almacen, request);
        Almacen guardado = almacenRepository.save(almacen);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdAlmacen().toString());
        audit.setValorNuevo(serializar(guardado));
        audit.setDescripcion("Almacen " + guardado.getNombre() + " creado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ACTUALIZAR_ALMACEN", entidad = "almacenes", modulo = "ALMACENES", descripcion = "Almacen actualizado")
    public Almacen actualizar(Long id, AlmacenRequest request) {
        validar(request, id);
        Almacen almacen = obtener(id);
        String anterior = serializar(almacen);
        aplicarDatos(almacen, request);
        Almacen guardado = almacenRepository.save(almacen);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdAlmacen().toString());
        audit.setValorAnterior(anterior);
        audit.setValorNuevo(serializar(guardado));
        audit.setDescripcion("Almacen " + guardado.getNombre() + " actualizado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ELIMINAR_ALMACEN", entidad = "almacenes", modulo = "ALMACENES", descripcion = "Almacen eliminado o desactivado")
    public void eliminar(Long id) {
        Almacen almacen = obtener(id);
        AuditData audit = new AuditData();
        audit.setEntidadId(almacen.getIdAlmacen().toString());
        audit.setValorAnterior(serializar(almacen));
        if (productoRepository.existsByAlmacenIdAlmacen(id)) {
            almacen.setEstado(false);
            almacenRepository.save(almacen);
            audit.setValorNuevo(serializar(almacen));
            audit.setDescripcion("Almacen " + almacen.getNombre() + " desactivado por tener productos asociados");
            AuditContext.set(audit);
            return;
        }
        almacenRepository.delete(almacen);
        audit.setDescripcion("Almacen " + almacen.getNombre() + " eliminado");
        AuditContext.set(audit);
    }

    private void aplicarDatos(Almacen almacen, AlmacenRequest request) {
        almacen.setNombre(request.getNombre().trim());
        almacen.setUbicacion(limpiar(request.getUbicacion()));
        almacen.setDescripcion(limpiar(request.getDescripcion()));
        almacen.setEstado(request.getEstado() != null ? request.getEstado() : true);
    }

    private void validar(AlmacenRequest request, Long idActual) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new BusinessException("Registro invalido, completar campos");
        }
        almacenRepository.findByNombreIgnoreCase(request.getNombre().trim())
                .filter(a -> idActual == null || !a.getIdAlmacen().equals(idActual))
                .ifPresent(a -> {
                    throw new BusinessException("Ya existe un almacen con ese nombre");
                });
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private String serializar(Almacen almacen) {
        return "{\"idAlmacen\":" + almacen.getIdAlmacen()
                + ",\"nombre\":\"" + almacen.getNombre()
                + "\",\"ubicacion\":\"" + almacen.getUbicacion()
                + "\",\"estado\":" + almacen.getEstado() + "}";
    }
}
