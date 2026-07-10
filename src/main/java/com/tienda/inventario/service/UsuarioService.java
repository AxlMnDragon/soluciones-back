package com.tienda.inventario.service;

import com.tienda.inventario.dto.CrearUsuarioRequest;
import com.tienda.inventario.audit.AuditContext;
import com.tienda.inventario.audit.AuditData;
import com.tienda.inventario.audit.Auditable;
import com.tienda.inventario.entity.Proveedor;
import com.tienda.inventario.entity.Rol;
import com.tienda.inventario.entity.Usuario;
import com.tienda.inventario.exception.BusinessException;
import com.tienda.inventario.repository.ProveedorRepository;
import com.tienda.inventario.repository.RolRepository;
import com.tienda.inventario.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProveedorRepository proveedorRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder,
                          ProveedorRepository proveedorRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.proveedorRepository = proveedorRepository;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAllWithRol();
    }

    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no existe"));
    }

    @Auditable(accion = "CREAR_USUARIO", entidad = "usuarios", modulo = "USUARIOS", descripcion = "Usuario almacenero creado")
    public Usuario crear(CrearUsuarioRequest request) {
        validarCreacion(request);
        Rol rol = rolAlmacenero();
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(request.getNombreUsuario().trim());
        usuario.setNombreEmpleado(request.getNombreEmpleado().trim());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(rol);
        usuario.setEstado(request.getEstado() != null ? request.getEstado() : true);
        Usuario guardado = usuarioRepository.save(usuario);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdUsuario().toString());
        audit.setValorNuevo("{\"nombreUsuario\":\"" + guardado.getNombreUsuario()
                + "\",\"nombreEmpleado\":\"" + guardado.getNombreEmpleado()
                + "\",\"rol\":\"" + rol.getNombreRol()
                + "\",\"estado\":" + guardado.getEstado() + "}");
        audit.setDescripcion("Usuario almacenero " + guardado.getNombreUsuario() + " creado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ACTUALIZAR_USUARIO", entidad = "usuarios", modulo = "USUARIOS", descripcion = "Usuario actualizado")
    public Usuario actualizar(Long id, CrearUsuarioRequest request, Long userIdLogueado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no existe"));
        String anterior = "{\"nombreUsuario\":\"" + usuario.getNombreUsuario()
                + "\",\"nombreEmpleado\":\"" + usuario.getNombreEmpleado()
                + "\",\"estado\":" + usuario.getEstado() + "}";
        if (usuario.getIdUsuario().equals(userIdLogueado) && Boolean.FALSE.equals(request.getEstado())) {
            throw new BusinessException("No puedes desactivar tu propia cuenta");
        }
        validarActualizacion(request, id);
        usuario.setNombreUsuario(request.getNombreUsuario().trim());
        usuario.setNombreEmpleado(request.getNombreEmpleado().trim());
        if (request.getEstado() != null) {
            usuario.setEstado(request.getEstado());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        Usuario guardado = usuarioRepository.save(usuario);
        AuditData audit = new AuditData();
        audit.setEntidadId(guardado.getIdUsuario().toString());
        audit.setValorAnterior(anterior);
        audit.setValorNuevo("{\"nombreUsuario\":\"" + guardado.getNombreUsuario()
                + "\",\"nombreEmpleado\":\"" + guardado.getNombreEmpleado()
                + "\",\"estado\":" + guardado.getEstado() + "}");
        audit.setDescripcion("Usuario " + guardado.getNombreUsuario() + " actualizado");
        AuditContext.set(audit);
        return guardado;
    }

    @Auditable(accion = "ELIMINAR_USUARIO", entidad = "usuarios", modulo = "USUARIOS", descripcion = "Usuario eliminado")
    public void eliminar(Long id, Long userIdLogueado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no existe"));
        if (usuario.getIdUsuario().equals(userIdLogueado)) {
            throw new BusinessException("No puedes eliminar tu propia cuenta");
        }
        if (usuario.getRol() != null && "ADMINISTRADOR".equals(usuario.getRol().getNombreRol())) {
            throw new BusinessException("El administrador solo puede eliminarse desde la base de datos");
        }
        AuditData audit = new AuditData();
        audit.setEntidadId(usuario.getIdUsuario().toString());
        audit.setValorAnterior("{\"nombreUsuario\":\"" + usuario.getNombreUsuario()
                + "\",\"rol\":\"" + (usuario.getRol() != null ? usuario.getRol().getNombreRol() : null) + "\"}");
        audit.setDescripcion("Usuario " + usuario.getNombreUsuario() + " eliminado");
        AuditContext.set(audit);
        usuarioRepository.delete(usuario);
    }

    public Proveedor obtenerProveedor(Long id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Proveedor no encontrado"));
    }

    public Usuario obtenerPorNombreUsuario(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado"));
    }

    private Rol rolAlmacenero() {
        return rolRepository.findByNombreRol("ALMACENERO")
                .orElseThrow(() -> new BusinessException("Rol ALMACENERO no existe"));
    }

    private void validarCreacion(CrearUsuarioRequest request) {
        validarActualizacion(request);
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("La contrasena es requerida");
        }
    }

    private void validarActualizacion(CrearUsuarioRequest request) {
        validarActualizacion(request, null);
    }

    private void validarActualizacion(CrearUsuarioRequest request, Long idActual) {
        if (request.getNombreUsuario() == null || request.getNombreUsuario().isBlank()
                || request.getNombreEmpleado() == null || request.getNombreEmpleado().isBlank()) {
            throw new BusinessException("Registro invalido, completar campos");
        }
        usuarioRepository.findByNombreUsuario(request.getNombreUsuario().trim())
                .filter(u -> idActual == null || !u.getIdUsuario().equals(idActual))
                .ifPresent(u -> {
                    throw new BusinessException("Ya existe un usuario con ese nombre");
                });
    }
}