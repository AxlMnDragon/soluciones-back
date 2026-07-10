package com.tienda.inventario.util;

import java.util.Arrays;
import java.util.List;

public class RucValidator {

    private static final List<String> PREFIJOS_VALIDOS = Arrays.asList("10", "15", "17", "20");

    public static boolean validarRuc(String ruc) {
        if (ruc == null || ruc.length() != 11) {
            return false;
        }
        if (!ruc.matches("\\d+")) {
            return false;
        }
        String prefijo = ruc.substring(0, 2);
        if (!PREFIJOS_VALIDOS.contains(prefijo)) {
            return false;
        }
        int[] pesos = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += Integer.parseInt(ruc.substring(i, i + 1)) * pesos[i];
        }
        int resto = suma % 11;
        int digitoVerificador = (resto == 0) ? 0 : (11 - resto);
        return digitoVerificador == Integer.parseInt(ruc.substring(10));
    }
}