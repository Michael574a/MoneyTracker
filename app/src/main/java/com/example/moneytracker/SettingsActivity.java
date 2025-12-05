package com.example.moneytracker;

import android.app.AlertDialog;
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

import com.example.moneytracker.MyApplication;
import com.example.moneytracker.R;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SettingsActivity extends AppCompatActivity {
    private EditText etName, etBudget, etMonthStartDay;
    private Spinner spCurrency;
    private Button btnUpdateRates, btnReset, btnSave;

    private Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://api.exchangerate-api.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build();
    private ExchangeApi api = retrofit.create(ExchangeApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);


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
        btnUpdateRates = findViewById(R.id.btn_update_rates);
        btnReset = findViewById(R.id.btn_reset);
        btnSave = findViewById(R.id.btn_save);


        List<String> currencyOptions = new ArrayList<>();
        currencyOptions.add("USD");
        currencyOptions.add("EUR");
        currencyOptions.add("MXN");
        currencyOptions.add("COP");
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, currencyOptions);
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCurrency.setAdapter(currencyAdapter);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        etName.setText(prefs.getString("name", ""));
        etBudget.setText(String.valueOf(prefs.getFloat("budget", 0)));
        etMonthStartDay.setText(String.valueOf(prefs.getInt("month_start_day", 1)));


        String currentCurrency = prefs.getString("currency", "USD");
        int position = currencyAdapter.getPosition(currentCurrency);
        if (position >= 0) {
            spCurrency.setSelection(position);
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
                editor.apply();

                Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show();
                finish(); // Cierra activity
            }
        });

        btnUpdateRates.setOnClickListener(v -> {
            String base = prefs.getString("currency", "USD"); // Usa moneda actual como base para cache
            api.getLatestRates(base).enqueue(new Callback<ExchangeResponse>() {
                @Override
                public void onResponse(Call<ExchangeResponse> call, Response<ExchangeResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Double> rates = response.body().rates;
                        // Cachea en prefs como JSON
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("cached_rates", new Gson().toJson(rates));
                        editor.putLong("cached_rates_time", System.currentTimeMillis());
                        editor.apply();
                        Toast.makeText(SettingsActivity.this, "Tasas actualizadas y cacheadas", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SettingsActivity.this, "Error al actualizar tasas", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ExchangeResponse> call, Throwable t) {
                    Toast.makeText(SettingsActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setMessage("¿Restablecer datos?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        Thread resetThread = new Thread(() -> {
                            try {
                                AppDao dao = MyApplication.getDatabase().appDao();
                                dao.deleteAllTransactions();
                                dao.deleteAllCategories();

                                dao.insertCategory(new Category("Alimentación", "EXPENSE", "ic_food", "#FF0000"));
                                dao.insertCategory(new Category("Transporte", "EXPENSE", "ic_transport", "#00FF00"));
                                dao.insertCategory(new Category("Educación", "EXPENSE", "ic_education", "#0000FF"));
                                dao.insertCategory(new Category("Entretenimiento", "EXPENSE", "ic_entertainment", "#FFFF00"));
                                dao.insertCategory(new Category("Salud", "EXPENSE", "ic_health", "#FF00FF"));
                                dao.insertCategory(new Category("Otros Gastos", "EXPENSE", "ic_other", "#00FFFF")); // Renombrado para evitar duplicado
                                dao.insertCategory(new Category("Salario", "INCOME", "ic_salary", "#FF0000"));
                                dao.insertCategory(new Category("Freelance", "INCOME", "ic_freelance", "#00FF00"));
                                dao.insertCategory(new Category("Beca", "INCOME", "ic_scholarship", "#0000FF"));
                                dao.insertCategory(new Category("Otros Ingresos", "INCOME", "ic_other", "#FFFF00")); // Renombrado
                                Log.d("Settings", "Datos restablecidos y categorías re-insertadas");
                            } catch (Exception e) {
                                Log.e("Settings", "Error en reset: " + e.getMessage());
                            }
                        });
                        resetThread.start();

                        // Espera thread
                        try {
                            resetThread.join();
                        } catch (InterruptedException e) {
                            Log.e("Settings", "Interrupción: " + e.getMessage());
                        }

                        Toast.makeText(this, "Datos restablecidos", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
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
