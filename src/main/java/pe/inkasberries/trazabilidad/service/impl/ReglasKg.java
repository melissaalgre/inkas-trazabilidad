package pe.inkasberries.trazabilidad.service.impl;

import pe.inkasberries.trazabilidad.util.Validador;

import java.math.BigDecimal;

/** Validaciones comunes de cantidades en kilos para todas las etapas. */
final class ReglasKg {

    static final BigDecimal MAXIMO = new BigDecimal("50000");

    private ReglasKg() {
    }

    /** Requerido, mayor que 0, máximo 50 000 y 2 decimales. */
    static void positivo(Validador v, BigDecimal kg, String campo) {
        v.requerido(kg, "Ingrese " + campo + ".")
                .condicion(kg == null || kg.signum() > 0, campo.substring(0, 1).toUpperCase() + campo.substring(1) + " deben ser mayores que 0.")
                .condicion(kg == null || kg.compareTo(MAXIMO) <= 0, campo.substring(0, 1).toUpperCase() + campo.substring(1) + " no pueden superar 50,000 kg.")
                .condicion(kg == null || kg.stripTrailingZeros().scale() <= 2, campo.substring(0, 1).toUpperCase() + campo.substring(1) + " admiten como máximo 2 decimales.");
    }

    /** Opcional (vacío = 0), no negativo y 2 decimales. */
    static void noNegativo(Validador v, BigDecimal kg, String campo) {
        v.condicion(kg == null || kg.signum() >= 0, campo + " no pueden ser negativos.")
                .condicion(kg == null || kg.compareTo(MAXIMO) <= 0, campo + " no pueden superar 50,000 kg.")
                .condicion(kg == null || kg.stripTrailingZeros().scale() <= 2, campo + " admiten como máximo 2 decimales.");
    }

    static BigDecimal escala(BigDecimal kg) {
        return kg == null ? BigDecimal.ZERO.setScale(2) : kg.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
