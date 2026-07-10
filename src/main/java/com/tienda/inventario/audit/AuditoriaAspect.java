package com.tienda.inventario.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tienda.inventario.service.AuditoriaService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class AuditoriaAspect {
    private final AuditoriaService auditoriaService;
    private final ObjectMapper objectMapper;

    public AuditoriaAspect(AuditoriaService auditoriaService, ObjectMapper objectMapper) {
        this.auditoriaService = auditoriaService;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(auditable)")
    public Object auditar(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            AuditData data = AuditContext.get();
            String entidadId = data != null && data.getEntidadId() != null ? data.getEntidadId() : extraerId(result);
            String valorNuevo = data != null && data.getValorNuevo() != null ? data.getValorNuevo() : serializar(result);
            String descripcion = data != null && data.getDescripcion() != null ? data.getDescripcion() : auditable.descripcion();
            auditoriaService.registrar(
                    usuarioActual(),
                    auditable.accion(),
                    auditable.entidad(),
                    entidadId,
                    data != null ? data.getValorAnterior() : null,
                    valorNuevo,
                    auditable.modulo(),
                    descripcion
            );
            return result;
        } finally {
            AuditContext.clear();
        }
    }

    private String extraerId(Object value) {
        if (value == null) return null;
        for (Method method : value.getClass().getMethods()) {
            if (method.getParameterCount() == 0 && method.getName().startsWith("getId")) {
                try {
                    Object id = method.invoke(value);
                    return id != null ? id.toString() : null;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private String serializar(Object value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            return value.toString();
        }
    }

    private String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "sistema";
    }
}
