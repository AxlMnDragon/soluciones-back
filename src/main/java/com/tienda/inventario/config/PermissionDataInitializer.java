package com.tienda.inventario.config;

import com.tienda.inventario.entity.Opcion;
import com.tienda.inventario.entity.Rol;
import com.tienda.inventario.repository.OpcionRepository;
import com.tienda.inventario.repository.RolRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PermissionDataInitializer implements CommandLineRunner {
    private final OpcionRepository opcionRepository;
    private final RolRepository rolRepository;

    public PermissionDataInitializer(OpcionRepository opcionRepository, RolRepository rolRepository) {
        this.opcionRepository = opcionRepository;
        this.rolRepository = rolRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, String> opciones = Map.ofEntries(
                Map.entry("DASHBOARD", "Panel principal"),
                Map.entry("PRODUCTOS", "Gestion de productos"),
                Map.entry("PROVEEDORES", "Gestion de proveedores"),
                Map.entry("CATEGORIAS", "Categorias"),
                Map.entry("MARCAS", "Marcas"),
                Map.entry("MOVIMIENTOS", "Movimientos"),
                Map.entry("KARDEX", "Kardex"),
                Map.entry("USUARIOS", "Gestion de usuarios"),
                Map.entry("ALMACENES", "Gestion de almacenes"),
                Map.entry("DEVOLUCIONES", "Gestion de devoluciones"),
                Map.entry("AUDITORIA", "Auditoria del sistema"),
                Map.entry("COMPROBANTES", "Comprobantes de compra/venta")
        );
        opciones.forEach(this::asegurarOpcion);

        rolRepository.findByNombreRol("ADMINISTRADOR").ifPresent(rol -> asignarPermisos(rol,
                "DASHBOARD", "PRODUCTOS", "PROVEEDORES", "CATEGORIAS", "MARCAS",
                "MOVIMIENTOS", "KARDEX", "USUARIOS", "ALMACENES", "DEVOLUCIONES", "AUDITORIA", "COMPROBANTES"
        ));
        rolRepository.findByNombreRol("ALMACENERO").ifPresent(rol -> asignarPermisos(rol,
                "DASHBOARD", "PRODUCTOS", "MOVIMIENTOS", "KARDEX", "ALMACENES", "DEVOLUCIONES", "COMPROBANTES"
        ));
    }

    private void asegurarOpcion(String codigo, String descripcion) {
        opcionRepository.findByCodigo(codigo).orElseGet(() -> {
            Opcion opcion = new Opcion();
            opcion.setCodigo(codigo);
            opcion.setDescripcion(descripcion);
            return opcionRepository.save(opcion);
        });
    }

    private void asignarPermisos(Rol rol, String... codigos) {
        for (String codigo : codigos) {
            opcionRepository.findByCodigo(codigo).ifPresent(rol.getOpciones()::add);
        }
        rolRepository.save(rol);
    }
}