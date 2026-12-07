package com.example.myapplication;

import java.util.regex.Pattern;

public final class MoneyParser {
    private static final Pattern MONTO_PATTERN = Pattern.compile("^\\d+([.,]\\d{1,2})?$");
    private static final int MAX_DIGITOS_ENTEROS = 9;

    private MoneyParser() {
    }

    /**
     * Convierte un monto escrito por el usuario a centavos.
     * Acepta ejemplos como "1250", "1250.5", "1250.50" y "1250,50".
     */
    public static long parseToCents(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa un monto");
        }

        String monto = texto.trim();
        if (!MONTO_PATTERN.matcher(monto).matches()) {
            throw new IllegalArgumentException("Usa un monto válido, por ejemplo 1250.50");
        }

        String normalizado = monto.replace(',', '.');
        int separador = normalizado.indexOf('.');
        String parteEntera = separador >= 0 ? normalizado.substring(0, separador) : normalizado;
        String parteDecimal = separador >= 0 ? normalizado.substring(separador + 1) : "";

        if (parteEntera.length() > MAX_DIGITOS_ENTEROS) {
            throw new IllegalArgumentException("El monto es demasiado grande");
        }

        long pesos = Long.parseLong(parteEntera);
        long centavos = 0;
        if (parteDecimal.length() == 1) {
            centavos = Long.parseLong(parteDecimal) * 10;
        } else if (parteDecimal.length() == 2) {
            centavos = Long.parseLong(parteDecimal);
        }

        long totalCentavos = Math.addExact(Math.multiplyExact(pesos, 100), centavos);
        if (totalCentavos <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        return totalCentavos;
    }
}
