package com.tienda.inventario.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRol;

    private String nombreRol;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rol_opcion",
        joinColumns = @JoinColumn(name = "id_rol"),
        inverseJoinColumns = @JoinColumn(name = "id_opcion")
    )
    private Set<Opcion> opciones = new HashSet<>();

    public Long getIdRol() { return idRol; }
    public void setIdRol(Long idRol) { this.idRol = idRol; }

    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }

    public Set<Opcion> getOpciones() { return opciones; }
    public void setOpciones(Set<Opcion> opciones) { this.opciones = opciones; }
}