package com.tienda.inventario.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class SecurityExpressions {

    private final OpcionSecurityService opcionSecurityService;

    public SecurityExpressions(OpcionSecurityService opcionSecurityService) {
        this.opcionSecurityService = opcionSecurityService;
    }

    public boolean tieneOpcion(Authentication auth, String codigo) {

        if (auth == null || auth.getName() == null) {
            return false;
        }

        return opcionSecurityService.tieneOpcion(auth.getName(), codigo);
    }
}