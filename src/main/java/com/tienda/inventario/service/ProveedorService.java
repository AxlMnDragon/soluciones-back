package com.tienda.inventario.service;

import com.tienda.inventario.dto.ProveedorRequest;
import com.tienda.inventario.audit.AuditContext;
import com.tienda.inventario.audit.AuditData;
import com.tienda.inventario.audit.Auditable;
import com.tienda.inventario.entity.Proveedor;
import com.tienda.inventario.exception.BusinessException;
import com.tienda.inventario.repository.ProveedorRepository;
import com.tienda.inventario.util.RucValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProveedorService {
    private final ProveedorRepository proveedorRepository;

    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    public List<Proveedor> listar() {
        return proveedorRepository.findAll();
    }

    public Proveedor obtener(Long id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Proveedor no existe"));
    }

    @Auditable(accion = "CREAR_PROVEEDOR", entidad = "proveedores", modulo = "PROVEEDORES", descripcion = "Proveedor creado")
    @Transactional
    public Proveedor crear(ProveedorRequest request) {
        validar(request);
        validarUnicidad(request, null);
        Proveedor proveedor = new Proveedor();
        aplicarDatos(proveedor, request);
        Proveedor guardado = proveedorRepository.save(proveedor);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdProveedor().toString());
        audit.setValorNuevo(serializar(guardado));
        audit.setDescripcion("Proveedor " + guardado.getNombreProveedor() + " creado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ACTUALIZAR_PROVEEDOR", entidad = "proveedores", modulo = "PROVEEDORES", descripcion = "Proveedor actualizado")
    @Transactional
    public Proveedor actualizar(Long id, ProveedorRequest request) {
        validar(request);
        validarUnicidad(request, id);
        Proveedor proveedor = obtener(id);
        String anterior = serializar(proveedor);
        aplicarDatos(proveedor, request);
        Proveedor guardado = proveedorRepository.save(proveedor);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdProveedor().toString());
        audit.setValorAnterior(anterior);
        audit.setValorNuevo(serializar(guardado));
        audit.setDescripcion("Proveedor " + guardado.getNombreProveedor() + " actualizado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ELIMINAR_PROVEEDOR", entidad = "proveedores", modulo = "PROVEEDORES", descripcion = "Proveedor eliminado")
    @Transactional
    public void eliminar(Long id) {
        Proveedor proveedor = obtener(id);
        AuditData audit = new AuditData();
        audit.setEntidadId(proveedor.getIdProveedor().toString());
        audit.setValorAnterior(serializar(proveedor));
        audit.setDescripcion("Proveedor " + proveedor.getNombreProveedor() + " eliminado");
        AuditContext.set(audit);
        proveedorRepository.delete(proveedor);
    }

    private void aplicarDatos(Proveedor proveedor, ProveedorRequest request) {
        proveedor.setNombreProveedor(request.getNombreProveedor().trim());
        proveedor.setRuc(request.getRuc().trim());
        proveedor.setTelefono(request.getTelefono().trim());
        proveedor.setCorreo(request.getCorreo().trim());
        proveedor.setDireccion(request.getDireccion().trim());
        if (request.getComentario() != null) {
            proveedor.setComentario(request.getComentario().trim());
        }
        if (request.getEstado() != null) {
            proveedor.setEstado(request.getEstado());
        }
    }

    private void validar(ProveedorRequest request) {
        if (request.getNombreProveedor() == null || request.getNombreProveedor().isBlank()) {
            throw new BusinessException("El nombre del proveedor es obligatorio");
        }
        if (request.getRuc() == null || request.getRuc().isBlank()) {
            throw new BusinessException("El RUC es obligatorio");
        }
        if (!RucValidator.validarRuc(request.getRuc())) {
            throw new BusinessException("El RUC ingresado no es válido (debe tener 11 dígitos, comenzar con 10, 15, 17 o 20, y dígito verificador correcto)");
        }
        if (request.getTelefono() == null || request.getTelefono().isBlank()) {
            throw new BusinessException("El teléfono es obligatorio");
        }
        String telefono = request.getTelefono().trim();
        if (!telefono.matches("^[0-9()+ .-]+$")) {
            throw new BusinessException("El teléfono contiene caracteres no válidos");
        }
        String soloNumeros = telefono.replaceAll("[^0-9]", "");
        if (soloNumeros.length() < 7) {
            throw new BusinessException("El teléfono debe tener al menos 7 dígitos numéricos");
        }
        if (soloNumeros.length() > 15) {
            throw new BusinessException("El teléfono no puede tener más de 15 dígitos numéricos");
        }
        if (request.getCorreo() == null || request.getCorreo().isBlank()) {
            throw new BusinessException("El correo es obligatorio");
        }
        if (!request.getCorreo().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new BusinessException("El correo debe tener un formato válido");
        }
        if (request.getDireccion() == null || request.getDireccion().isBlank()) {
            throw new BusinessException("La dirección es obligatoria");
        }
    }

    private void validarUnicidad(ProveedorRequest request, Long idActual) {
        proveedorRepository.findByRuc(request.getRuc().trim())
                .filter(p -> idActual == null || !p.getIdProveedor().equals(idActual))
                .ifPresent(p -> {
                    throw new BusinessException("Ya existe un proveedor con el RUC " + request.getRuc());
                });
    }

    private String serializar(Proveedor proveedor) {
        return "{\"idProveedor\":" + proveedor.getIdProveedor()
                + ",\"nombreProveedor\":\"" + proveedor.getNombreProveedor()
                + "\",\"ruc\":\"" + proveedor.getRuc()
                + "\",\"estado\":" + proveedor.getEstado() + "}";
    }
}