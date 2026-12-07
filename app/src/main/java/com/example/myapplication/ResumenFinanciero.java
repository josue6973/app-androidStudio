package com.example.myapplication;

public final class ResumenFinanciero {
    private final long ingresosCentavos;
    private final long gastosFijosCentavos;
    private final long gastosVariablesCentavos;

    public ResumenFinanciero(
            long ingresosCentavos,
            long gastosFijosCentavos,
            long gastosVariablesCentavos
    ) {
        this.ingresosCentavos = ingresosCentavos;
        this.gastosFijosCentavos = gastosFijosCentavos;
        this.gastosVariablesCentavos = gastosVariablesCentavos;
    }

    public long getIngresosCentavos() {
        return ingresosCentavos;
    }

    public long getGastosFijosCentavos() {
        return gastosFijosCentavos;
    }

    public long getGastosVariablesCentavos() {
        return gastosVariablesCentavos;
    }

    public long getSaldoCentavos() {
        return ingresosCentavos - gastosFijosCentavos - gastosVariablesCentavos;
    }
}
