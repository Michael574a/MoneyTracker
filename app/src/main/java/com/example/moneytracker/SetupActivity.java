package com.example.moneytracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Insets;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.ArrayList;
import java.util.List;

public class SetupActivity extends AppCompatActivity {
    private EditText etName, etBudget, etMonthStartDay;
    private Spinner spCurrency;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this); // Si usas EdgeToEdge, asegúrate de que esté importado correctamente
        setContentView(R.layout.activity_setup);

        // Manejo de insets (barras del sistema)
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            WindowInsetsControllerCompat windowInsetsController =
                    WindowCompat.getInsetsController(getWindow(), mainView);
            windowInsetsController.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
            mainView.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        etName = findViewById(R.id.et_name);
        etBudget = findViewById(R.id.et_budget);
        spCurrency = findViewById(R.id.sp_currency);
        etMonthStartDay = findViewById(R.id.et_month_start_day);
        btnSave = findViewById(R.id.btn_save);

        // Configura adapter para spCurrency con opciones fijas
        List<String> currencyOptions = new ArrayList<>();
        currencyOptions.add("USD");
        currencyOptions.add("EUR");
        currencyOptions.add("MXN"); // Agrega más según necesites
        currencyOptions.add("COP");
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, currencyOptions);
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCurrency.setAdapter(currencyAdapter);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (!prefs.getBoolean("first_time", true)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                String name = etName.getText().toString();
                float budget = Float.parseFloat(etBudget.getText().toString());
                String currency = spCurrency.getSelectedItem().toString();
                int day = Integer.parseInt(etMonthStartDay.getText().toString());

                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("name", name);
                editor.putFloat("budget", budget);
                editor.putString("currency", currency);
                editor.putInt("month_start_day", day);
                editor.putBoolean("first_time", false);
                editor.apply();

                // Predefine categorías en thread y espera a que termine antes de navegar
                Thread insertThread = new Thread(() -> {
                    try {
                        AppDao dao = MyApplication.getDatabase().appDao();
                        // Gastos
                        dao.insertCategory(new Category("Alimentación", "EXPENSE", "ic_food", "#FF0000"));
                        dao.insertCategory(new Category("Transporte", "EXPENSE", "ic_transport", "#00FF00"));
                        dao.insertCategory(new Category("Educación", "EXPENSE", "ic_education", "#0000FF"));
                        dao.insertCategory(new Category("Entretenimiento", "EXPENSE", "ic_entertainment", "#FFFF00"));
                        dao.insertCategory(new Category("Salud", "EXPENSE", "ic_health", "#FF00FF"));
                        dao.insertCategory(new Category("Otros", "EXPENSE", "ic_other", "#00FFFF"));
                        // Ingresos
                        dao.insertCategory(new Category("Salario", "INCOME", "ic_salary", "#FF0000"));
                        dao.insertCategory(new Category("Freelance", "INCOME", "ic_freelance", "#00FF00"));
                        dao.insertCategory(new Category("Beca", "INCOME", "ic_scholarship", "#0000FF"));
                        dao.insertCategory(new Category("Otros", "INCOME", "ic_other", "#FFFF00"));
                        Log.d("SetupActivity", "Categorías insertadas exitosamente");
                    } catch (Exception e) {
                        Log.e("SetupActivity", "Error insertando categorías: " + e.getMessage());
                    }
                });
                insertThread.start();

                // Espera a que el thread termine (para desarrollo; en prod usa callbacks)
                try {
                    insertThread.join(); // Espera max 5 segundos o ajusta
                } catch (InterruptedException e) {
                    Log.e("SetupActivity", "Interrupción en thread: " + e.getMessage());
                }

                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });
    }

    private boolean validateInputs() {
        if (TextUtils.isEmpty(etName.getText().toString())) {
            Toast.makeText(this, "Ingresa tu nombre", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(etBudget.getText().toString())) {
            Toast.makeText(this, "Ingresa el presupuesto", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Float.parseFloat(etBudget.getText().toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Presupuesto inválido", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spCurrency.getSelectedItem() == null) {
            Toast.makeText(this, "Selecciona una moneda", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(etMonthStartDay.getText().toString())) {
            Toast.makeText(this, "Ingresa el día de inicio del mes", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int day = Integer.parseInt(etMonthStartDay.getText().toString());
            if (day < 1 || day > 31) {
                Toast.makeText(this, "Día inválido (1-31)", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Día inválido", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}