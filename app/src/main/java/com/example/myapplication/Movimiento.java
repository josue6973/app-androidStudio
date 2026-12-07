package com.example.myapplication;

import java.util.Objects;

public final class Movimiento {
    private final long id;
    private final String concepto;
    private final long montoCentavos;
    private final TipoMovimiento tipo;
    private final long fechaMillis;

    public Movimiento(
            long id,
            String concepto,
            long montoCentavos,
            TipoMovimiento tipo,
            long fechaMillis
    ) {
        this.id = id;
        this.concepto = Objects.requireNonNull(concepto, "concepto");
        this.montoCentavos = montoCentavos;
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.fechaMillis = fechaMillis;
    }

    public long getId() {
        return id;
    }

    public String getConcepto() {
        return concepto;
    }

    public long getMontoCentavos() {
        return montoCentavos;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public long getFechaMillis() {
        return fechaMillis;
    }

    public boolean esIngreso() {
        return tipo == TipoMovimiento.INGRESO;
    }
}
