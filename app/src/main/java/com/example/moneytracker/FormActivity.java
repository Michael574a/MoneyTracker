package com.example.moneytracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class FormActivity extends AppCompatActivity {
    private Spinner spType, spCategory, spPaymentMethod,spCurrency;
    private EditText etAmount, etDescription, etDate;
    private Button btnConvert, btnSave;
    private double convertedAmount;

    private Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://api.exchangerate-api.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build();
    private ExchangeApi api = retrofit.create(ExchangeApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        spType = findViewById(R.id.sp_type);
        spCategory = findViewById(R.id.sp_category);
        spPaymentMethod = findViewById(R.id.sp_payment_method);
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        etDate = findViewById(R.id.et_date);
        btnConvert = findViewById(R.id.btn_convert);
        btnSave = findViewById(R.id.btn_save);
        spCurrency = findViewById(R.id.sp_currency);


        List<String> typeOptions = new ArrayList<>();
        typeOptions.add("INGRESO");
        typeOptions.add("GASTO");
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, typeOptions);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        List<String> paymentOptions = new ArrayList<>();
        paymentOptions.add("Efectivo");
        paymentOptions.add("Tarjeta");
        paymentOptions.add("Transferencia");
        paymentOptions.add("Otro");
        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, paymentOptions);
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPaymentMethod.setAdapter(paymentAdapter);

        loadCategories();

        List<String> currencyOptions = new ArrayList<>();
        currencyOptions.add("USD");
        currencyOptions.add("EUR");
        currencyOptions.add("MXN");
        currencyOptions.add("COP");
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, currencyOptions);
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCurrency.setAdapter(currencyAdapter);

        etDate.setFocusable(false);
        etDate.setOnClickListener(v -> showDatePickerDialog());


        btnConvert.setOnClickListener(v -> {
            if (etAmount.getText().toString().isEmpty()) {
                Toast.makeText(this, "Ingresa un monto", Toast.LENGTH_SHORT).show();
                return;
            }
            String fromCurrency = spCurrency.getSelectedItem().toString();
            double amount = Double.parseDouble(etAmount.getText().toString());
            String toCurrency = getSharedPreferences("app_prefs", MODE_PRIVATE).getString("currency", "USD");

            api.getLatestRates(fromCurrency).enqueue(new Callback<ExchangeResponse>() {
                @Override
                public void onResponse(Call<ExchangeResponse> call, Response<ExchangeResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Double rate = response.body().rates.get(toCurrency);
                        if (rate != null) {
                            convertedAmount = amount * rate;
                            etAmount.setText(String.valueOf(convertedAmount));
                            Toast.makeText(FormActivity.this, "Convertido a " + toCurrency, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(FormActivity.this, "Tasa no disponible", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<ExchangeResponse> call, Throwable t) {
                    Toast.makeText(FormActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                String type = spType.getSelectedItem().toString();
                double amount = Double.parseDouble(etAmount.getText().toString());
                String category = spCategory.getSelectedItem().toString();
                String description = etDescription.getText().toString();
                String date = etDate.getText().toString();
                String paymentMethod = spPaymentMethod.getSelectedItem().toString();

                Transaction transaction = new Transaction(type, amount, category, description, date, paymentMethod);

                new Thread(() -> {
                    AppDao dao = MyApplication.getDatabase().appDao();
                    dao.insertTransaction(transaction); // O update si es edición
                    runOnUiThread(() -> {
                        Toast.makeText(FormActivity.this, "Transacción guardada", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }).start();
            }
        });
    }

    private void loadCategories() {
        new Thread(() -> {
            AppDao dao = MyApplication.getDatabase().appDao();
            List<Category> categories = dao.getAllCategories();
            List<String> categoryNames = new ArrayList<>();
            for (Category cat : categories) {
                categoryNames.add(cat.name);
            }
            runOnUiThread(() -> {
                if (categoryNames.isEmpty()) {
                    Toast.makeText(this, "No hay categorías disponibles", Toast.LENGTH_SHORT).show();
                }
                ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
                categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spCategory.setAdapter(categoryAdapter);
            });
        }).start();
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            calendar.set(selectedYear, selectedMonth, selectedDay);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            etDate.setText(sdf.format(calendar.getTime()));
        }, year, month, day);
        datePickerDialog.show();
    }

    private boolean validateInputs() {
        if (etAmount.getText().toString().isEmpty() || Double.parseDouble(etAmount.getText().toString()) <= 0) {
            Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etDate.getText().toString().isEmpty()) {
            Toast.makeText(this, "Selecciona una fecha", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}