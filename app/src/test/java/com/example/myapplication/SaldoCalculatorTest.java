package com.example.myapplication;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

public class SaldoCalculatorTest {
    @Test
    public void calcular_separaTotalesYCalculaSaldo() {
        List<Movimiento> movimientos = List.of(
                new Movimiento(1, "Sueldo", 1_000_000, TipoMovimiento.INGRESO, 1),
                new Movimiento(2, "Renta", 300_000, TipoMovimiento.GASTO_FIJO, 2),
                new Movimiento(3, "Despensa", 125_050, TipoMovimiento.GASTO_VARIABLE, 3)
        );

        ResumenFinanciero resumen = SaldoCalculator.calcular(movimientos);

        assertEquals(1_000_000, resumen.getIngresosCentavos());
        assertEquals(300_000, resumen.getGastosFijosCentavos());
        assertEquals(125_050, resumen.getGastosVariablesCentavos());
        assertEquals(574_950, resumen.getSaldoCentavos());
    }

    @Test
    public void calcular_sinMovimientosDevuelveCero() {
        ResumenFinanciero resumen = SaldoCalculator.calcular(List.of());

        assertEquals(0, resumen.getIngresosCentavos());
        assertEquals(0, resumen.getGastosFijosCentavos());
        assertEquals(0, resumen.getGastosVariablesCentavos());
        assertEquals(0, resumen.getSaldoCentavos());
    }
}
