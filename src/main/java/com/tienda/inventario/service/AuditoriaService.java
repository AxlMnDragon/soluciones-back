package com.tienda.inventario.service;

import com.tienda.inventario.entity.Auditoria;
import com.tienda.inventario.entity.Usuario;
import com.tienda.inventario.repository.AuditoriaRepository;
import com.tienda.inventario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public void registrar(String usuario, String accion, String tabla, String registro) {
        registrar(usuario, accion, tabla, null, null, registro, tabla, registro);
    }

    public void registrar(String usuario, String accion, String entidad, String entidadId,
                          String valorAnterior, String valorNuevo, String modulo,
                          String descripcion) {
        Auditoria auditoria = new Auditoria();
        Usuario usuarioActual = usuario != null ? usuarioRepository.findByNombreUsuario(usuario).orElse(null) : null;
        auditoria.setIdUsuario(usuarioActual != null ? usuarioActual.getIdUsuario() : null);
        auditoria.setUsuario(usuarioActual != null ? usuarioActual.getNombreEmpleado() : "sistema");
        auditoria.setNombreCuenta(usuario != null ? usuario : "sistema");
        auditoria.setRolUsuario(usuarioActual != null && usuarioActual.getRol() != null
                ? usuarioActual.getRol().getNombreRol()
                : "SISTEMA");
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(entidadId);
        auditoria.setValorAnterior(valorAnterior);
        auditoria.setValorNuevo(valorNuevo);
        auditoria.setModulo(modulo);
        auditoria.setDescripcion(descripcion);
        auditoriaRepository.save(auditoria);
    }

    public List<Auditoria> listar() {
        return auditoriaRepository.findAllByOrderByFechaDesc();
    }
}
