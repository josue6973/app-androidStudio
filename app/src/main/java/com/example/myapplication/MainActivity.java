package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvSaldoDisponible, tvTotalIngresos, tvTotalGastos;
    private EditText etConcepto, etMonto;
    private Spinner spTipoMovimiento;
    private Button btnAgregar;

    private double totalIngresos = 0.0;
    private double totalGastos = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Vinculación de componentes
        tvSaldoDisponible = findViewById(R.id.tvSaldoDisponible);
        tvTotalIngresos = findViewById(R.id.tvTotalIngresos);
        tvTotalGastos = findViewById(R.id.tvTotalGastos);

        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);

        spTipoMovimiento = findViewById(R.id.spTipoMovimiento);
        btnAgregar = findViewById(R.id.btnAgregar);

        // Opciones del Spinner
        String[] opciones = {"Ingreso", "Gasto Fijo / Variable"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                opciones
        );
        spTipoMovimiento.setAdapter(adapter);

        // Evento del botón
        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                procesarMovimiento();
            }
        });
    }

    private void procesarMovimiento() {
        String concepto = etConcepto.getText().toString().trim();
        String montoTexto = etMonto.getText().toString().trim();

        if (concepto.isEmpty() || montoTexto.isEmpty()) {
            Toast.makeText(this, "Ingresa un concepto y un monto válido", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto = Double.parseDouble(montoTexto);
        String tipo = spTipoMovimiento.getSelectedItem().toString();

        if (tipo.equals("Ingreso")) {
            totalIngresos += monto;
        } else {
            totalGastos += monto;
        }

        actualizarDashboard();

        // Limpiar cajas de texto
        etConcepto.setText("");
        etMonto.setText("");
        etConcepto.requestFocus();
    }

    private void actualizarDashboard() {
        double saldoDisponible = totalIngresos - totalGastos;

        tvSaldoDisponible.setText(String.format("$%.2f", saldoDisponible));
        tvTotalIngresos.setText(String.format("Ingresos: $%.2f", totalIngresos));
        tvTotalGastos.setText(String.format("Gastos: $%.2f", totalGastos));

        if (saldoDisponible < 0) {
            tvSaldoDisponible.setTextColor(Color.RED);
        } else {
            tvSaldoDisponible.setTextColor(Color.parseColor("#2E7D32"));
        }
    }
}