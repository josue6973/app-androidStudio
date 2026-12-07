package com.example.myapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Declaración de variables para componentes
    private TextView tvSaldoDisponible, tvTotalIngresos, tvTotalGastosFijos;
    private EditText etConceptoFijo, etMontoFijo, etConcepto, etMonto;
    private Button btnAgregarFijo, btnAgregar;
    private Spinner spTipoMovimiento;
    private LinearLayout containerGastosFijos;

    // Variables financieras para el cálculo del Saldo Libre
    private double sumaIngresos = 0.0;
    private double sumaGastosFijos = 0.0;
    private double sumaGastosVariables = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Vincular vistas del XML
        tvSaldoDisponible = findViewById(R.id.tvSaldoDisponible);
        tvTotalIngresos = findViewById(R.id.tvTotalIngresos);
        tvTotalGastosFijos = findViewById(R.id.tvTotalGastosFijos);

        etConceptoFijo = findViewById(R.id.etConceptoFijo);
        etMontoFijo = findViewById(R.id.etMontoFijo);
        btnAgregarFijo = findViewById(R.id.btnAgregarFijo);
        containerGastosFijos = findViewById(R.id.containerGastosFijos);

        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);
        spTipoMovimiento = findViewById(R.id.spTipoMovimiento);
        btnAgregar = findViewById(R.id.btnAgregar);

        // 2. Poblar Spinner
        String[] opciones = {"Ingreso", "Gasto Variable"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                opciones
        );
        spTipoMovimiento.setAdapter(adapter);

        // 3. Listener para Gastos Fijos (Luz, Renta, Gasolina, etc.)
        btnAgregarFijo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarGastoFijo();
            }
        });

        // 4. Listener para Movimientos Diarios (Ingresos o Gastos Variables)
        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarMovimientoDiario();
            }
        });
    }

    private void agregarGastoFijo() {
        String concepto = etConceptoFijo.getText().toString().trim();
        String montoTxt = etMontoFijo.getText().toString().trim();

        if (concepto.isEmpty() || montoTxt.isEmpty()) {
            Toast.makeText(this, "Ingresa concepto y monto del gasto fijo", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto = Double.parseDouble(montoTxt);
        sumaGastosFijos += monto;

        // Añadir elemento visual a la lista de fijos
        TextView tvFijo = new TextView(this);
        tvFijo.setText(String.format("• %s: -$%.2f / mes", concepto, monto));
        tvFijo.setTextSize(14);
        tvFijo.setTextColor(Color.parseColor("#C62828"));
        tvFijo.setPadding(12, 8, 12, 8);
        containerGastosFijos.addView(tvFijo);

        recalcularSaldoReal();

        etConceptoFijo.setText("");
        etMontoFijo.setText("");
    }

    private void agregarMovimientoDiario() {
        String concepto = etConcepto.getText().toString().trim();
        String montoTxt = etMonto.getText().toString().trim();

        if (concepto.isEmpty() || montoTxt.isEmpty()) {
            Toast.makeText(this, "Ingresa concepto y monto", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto = Double.parseDouble(montoTxt);
        String tipo = spTipoMovimiento.getSelectedItem().toString();

        if (tipo.equals("Ingreso")) {
            sumaIngresos += monto;
        } else {
            sumaGastosVariables += monto;
        }

        recalcularSaldoReal();

        etConcepto.setText("");
        etMonto.setText("");
        etConcepto.requestFocus();
    }

    private void recalcularSaldoReal() {
        // Saldo Real Libre = Ingresos totales - Gastos Fijos apartados - Gastos Variables
        double totalComprometido = sumaGastosFijos + sumaGastosVariables;
        double saldoRealLibre = sumaIngresos - totalComprometido;

        tvSaldoDisponible.setText(String.format("$%.2f", saldoRealLibre));
        tvTotalIngresos.setText(String.format("Ingresos: $%.2f", sumaIngresos));
        tvTotalGastosFijos.setText(String.format("Fijos Mes: $%.2f", sumaGastosFijos));

        // Verde si alcanza y sobra dinero; Rojo si los gastos superan los ingresos
        if (saldoRealLibre < 0) {
            tvSaldoDisponible.setTextColor(Color.RED);
        } else {
            tvSaldoDisponible.setTextColor(Color.parseColor("#2E7D32"));
        }
    }
}