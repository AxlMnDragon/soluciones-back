package com.tienda.inventario.dto;

import java.util.List;

public class LoginResponse {

    private String token;
    private String rol;
    private String nombreEmpleado;
    private String nombreUsuario;
    private List<String> opciones;

    public LoginResponse(String token, String rol, String nombreEmpleado, String nombreUsuario, List<String> opciones) {
        this.token = token;
        this.rol = rol;
        this.nombreEmpleado = nombreEmpleado;
        this.nombreUsuario = nombreUsuario;
        this.opciones = opciones;
    }

    public String getToken() {
        return token;
    }

    public String getRol() {
        return rol;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public List<String> getOpciones() {
        return opciones;
    }
}