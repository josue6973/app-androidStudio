package com.example.myapplication;

import java.util.List;

public final class SaldoCalculator {
    private SaldoCalculator() {
    }

    public static ResumenFinanciero calcular(List<Movimiento> movimientos) {
        long ingresos = 0;
        long gastosFijos = 0;
        long gastosVariables = 0;

        for (Movimiento movimiento : movimientos) {
            switch (movimiento.getTipo()) {
                case INGRESO:
                    ingresos = Math.addExact(ingresos, movimiento.getMontoCentavos());
                    break;
                case GASTO_FIJO:
                    gastosFijos = Math.addExact(gastosFijos, movimiento.getMontoCentavos());
                    break;
                case GASTO_VARIABLE:
                    gastosVariables = Math.addExact(
                            gastosVariables,
                            movimiento.getMontoCentavos()
                    );
                    break;
            }
        }

        return new ResumenFinanciero(ingresos, gastosFijos, gastosVariables);
    }
}
