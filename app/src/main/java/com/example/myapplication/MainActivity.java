package com.example.myapplication;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int MAX_CONCEPTO_LENGTH = 80;

    private TextView tvSaldoDisponible;
    private TextView tvTotalIngresos;
    private TextView tvTotalGastosFijos;
    private TextView tvTotalGastosVariables;
    private TextView tvGastosFijosVacio;
    private TextView tvHistorialVacio;
    private EditText etConceptoFijo;
    private EditText etMontoFijo;
    private EditText etConcepto;
    private EditText etMonto;
    private Spinner spTipoMovimiento;
    private LinearLayout containerGastosFijos;
    private LinearLayout containerHistorial;

    private MovimientoDbHelper dbHelper;
    private NumberFormat currencyFormat;
    private DateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new MovimientoDbHelper(this);
        Locale locale = Locale.forLanguageTag("es-MX");
        currencyFormat = NumberFormat.getCurrencyInstance(locale);
        dateFormat = DateFormat.getDateTimeInstance(
                DateFormat.SHORT,
                DateFormat.SHORT,
                locale
        );

        vincularVistas();
        configurarSpinner();

        findViewById(R.id.btnAgregarFijo).setOnClickListener(
                v -> agregarMovimiento(
                        etConceptoFijo,
                        etMontoFijo,
                        TipoMovimiento.GASTO_FIJO
                )
        );
        findViewById(R.id.btnAgregar).setOnClickListener(
                v -> agregarMovimiento(
                        etConcepto,
                        etMonto,
                        spTipoMovimiento.getSelectedItemPosition() == 0
                                ? TipoMovimiento.INGRESO
                                : TipoMovimiento.GASTO_VARIABLE
                )
        );

        cargarYRenderizar();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    private void vincularVistas() {
        tvSaldoDisponible = findViewById(R.id.tvSaldoDisponible);
        tvTotalIngresos = findViewById(R.id.tvTotalIngresos);
        tvTotalGastosFijos = findViewById(R.id.tvTotalGastosFijos);
        tvTotalGastosVariables = findViewById(R.id.tvTotalGastosVariables);
        tvGastosFijosVacio = findViewById(R.id.tvGastosFijosVacio);
        tvHistorialVacio = findViewById(R.id.tvHistorialVacio);

        etConceptoFijo = findViewById(R.id.etConceptoFijo);
        etMontoFijo = findViewById(R.id.etMontoFijo);
        containerGastosFijos = findViewById(R.id.containerGastosFijos);

        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);
        spTipoMovimiento = findViewById(R.id.spTipoMovimiento);
        containerHistorial = findViewById(R.id.containerHistorial);
    }

    private void configurarSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.tipos_movimiento_diario,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTipoMovimiento.setAdapter(adapter);
    }

    private void agregarMovimiento(
            EditText conceptoInput,
            EditText montoInput,
            TipoMovimiento tipo
    ) {
        String concepto = conceptoInput.getText().toString().trim();
        if (concepto.isEmpty()) {
            conceptoInput.setError(getString(R.string.error_concepto_vacio));
            conceptoInput.requestFocus();
            return;
        }
        if (concepto.length() > MAX_CONCEPTO_LENGTH) {
            conceptoInput.setError(getString(R.string.error_concepto_largo));
            conceptoInput.requestFocus();
            return;
        }

        long montoCentavos;
        try {
            montoCentavos = MoneyParser.parseToCents(montoInput.getText().toString());
        } catch (IllegalArgumentException e) {
            montoInput.setError(e.getMessage());
            montoInput.requestFocus();
            return;
        }

        Movimiento movimiento = new Movimiento(
                0,
                concepto,
                montoCentavos,
                tipo,
                System.currentTimeMillis()
        );
        long id = dbHelper.insertar(movimiento);
        if (id == -1) {
            Toast.makeText(this, R.string.error_guardar_movimiento, Toast.LENGTH_SHORT).show();
            return;
        }

        conceptoInput.setText("");
        montoInput.setText("");
        conceptoInput.setError(null);
        montoInput.setError(null);
        conceptoInput.requestFocus();
        cargarYRenderizar();
    }

    private void cargarYRenderizar() {
        List<Movimiento> movimientos = dbHelper.obtenerTodos();
        ResumenFinanciero resumen = SaldoCalculator.calcular(movimientos);

        tvSaldoDisponible.setText(formatearDinero(resumen.getSaldoCentavos()));
        tvSaldoDisponible.setTextColor(ContextCompat.getColor(
                this,
                resumen.getSaldoCentavos() < 0 ? R.color.gasto : R.color.ingreso
        ));
        tvTotalIngresos.setText(getString(
                R.string.total_ingresos,
                formatearDinero(resumen.getIngresosCentavos())
        ));
        tvTotalGastosFijos.setText(getString(
                R.string.total_gastos_fijos,
                formatearDinero(resumen.getGastosFijosCentavos())
        ));
        tvTotalGastosVariables.setText(getString(
                R.string.total_gastos_variables,
                formatearDinero(resumen.getGastosVariablesCentavos())
        ));

        renderizarGastosFijos(movimientos);
        renderizarHistorial(movimientos);
    }

    private void renderizarGastosFijos(List<Movimiento> movimientos) {
        containerGastosFijos.removeAllViews();
        boolean hayGastosFijos = false;

        for (Movimiento movimiento : movimientos) {
            if (movimiento.getTipo() != TipoMovimiento.GASTO_FIJO) {
                continue;
            }
            hayGastosFijos = true;
            TextView item = new TextView(this);
            item.setText(getString(
                    R.string.gasto_fijo_item,
                    movimiento.getConcepto(),
                    formatearDinero(movimiento.getMontoCentavos())
            ));
            item.setTextSize(14);
            item.setTextColor(ContextCompat.getColor(this, R.color.gasto));
            item.setPadding(dp(12), dp(8), dp(12), dp(8));
            containerGastosFijos.addView(item);
        }

        tvGastosFijosVacio.setVisibility(hayGastosFijos ? View.GONE : View.VISIBLE);
    }

    private void renderizarHistorial(List<Movimiento> movimientos) {
        containerHistorial.removeAllViews();
        tvHistorialVacio.setVisibility(movimientos.isEmpty() ? View.VISIBLE : View.GONE);

        for (Movimiento movimiento : movimientos) {
            containerHistorial.addView(crearFilaHistorial(movimiento));
        }
    }

    private View crearFilaHistorial(Movimiento movimiento) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(8), dp(8), dp(8));

        TextView descripcion = new TextView(this);
        descripcion.setText(getString(
                R.string.historial_descripcion,
                movimiento.getConcepto(),
                etiquetaTipo(movimiento.getTipo()),
                dateFormat.format(new Date(movimiento.getFechaMillis()))
        ));
        descripcion.setTextSize(14);
        LinearLayout.LayoutParams descripcionParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        );
        row.addView(descripcion, descripcionParams);

        TextView monto = new TextView(this);
        monto.setText(getString(
                movimiento.esIngreso() ? R.string.monto_positivo : R.string.monto_negativo,
                formatearDinero(movimiento.getMontoCentavos())
        ));
        monto.setTextSize(14);
        monto.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        monto.setTextColor(ContextCompat.getColor(
                this,
                movimiento.esIngreso() ? R.color.ingreso : R.color.gasto
        ));
        row.addView(monto);

        Button eliminar = new Button(this);
        eliminar.setText(R.string.eliminar_simbolo);
        eliminar.setContentDescription(getString(
                R.string.eliminar_movimiento_descripcion,
                movimiento.getConcepto()
        ));
        eliminar.setMinWidth(dp(48));
        eliminar.setMinHeight(dp(48));
        eliminar.setOnClickListener(v -> confirmarEliminacion(movimiento));
        row.addView(eliminar);

        return row;
    }

    private void confirmarEliminacion(Movimiento movimiento) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.eliminar_movimiento_titulo)
                .setMessage(getString(
                        R.string.eliminar_movimiento_mensaje,
                        movimiento.getConcepto(),
                        formatearDinero(movimiento.getMontoCentavos())
                ))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    if (dbHelper.eliminar(movimiento.getId())) {
                        Toast.makeText(
                                this,
                                R.string.movimiento_eliminado,
                                Toast.LENGTH_SHORT
                        ).show();
                        cargarYRenderizar();
                    } else {
                        Toast.makeText(
                                this,
                                R.string.error_eliminar_movimiento,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    private String etiquetaTipo(TipoMovimiento tipo) {
        switch (tipo) {
            case INGRESO:
                return getString(R.string.tipo_ingreso);
            case GASTO_VARIABLE:
                return getString(R.string.tipo_gasto_variable);
            case GASTO_FIJO:
            default:
                return getString(R.string.tipo_gasto_fijo);
        }
    }

    private String formatearDinero(long centavos) {
        return currencyFormat.format(BigDecimal.valueOf(centavos, 2));
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}
