package com.example.moneytracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class TransactionsActivity extends AppCompatActivity {
    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private Spinner spType, spCategory;
    private EditText etStartDate, etEndDate; // Para rango de fechas con DatePicker
    private Button btnApplyFilters;
    private List<Category> categories; // Para cargar en spCategory

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_transactions);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializa vistas
        rvTransactions = findViewById(R.id.rv_transactions);
        spType = findViewById(R.id.sp_type);
        spCategory = findViewById(R.id.sp_category);
        etStartDate = findViewById(R.id.et_start_date);
        etEndDate = findViewById(R.id.et_end_date);
        btnApplyFilters = findViewById(R.id.btn_apply_filters);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));


        List<String> typeOptions = new ArrayList<>();
        typeOptions.add("Todos");
        typeOptions.add("INGRESO");
        typeOptions.add("GASTO");
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, typeOptions);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);


        loadCategories();


        etStartDate.setFocusable(false);
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setFocusable(false);
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));


        loadTransactions(null, null, null, null); // Sin filtros iniciales


        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Transaction transaction = adapter.getItem(position);
                if (transaction != null) {
                    new Thread(() -> {
                        MyApplication.getDatabase().appDao().deleteTransaction(transaction);
                        runOnUiThread(() -> loadTransactions(null, null, null, null)); // Recarga lista
                    }).start();
                }
            }
        });
        helper.attachToRecyclerView(rvTransactions);


        btnApplyFilters.setOnClickListener(v -> {
            String type = spType.getSelectedItem().toString().equals("Todos") ? null : spType.getSelectedItem().toString();
            String category = spCategory.getSelectedItem() != null ? spCategory.getSelectedItem().toString() : null;
            String startDate = etStartDate.getText().toString();
            String endDate = etEndDate.getText().toString();
            loadTransactions(type, category, startDate, endDate);
        });
    }

    private void loadCategories() {
        new Thread(() -> {
            AppDao dao = MyApplication.getDatabase().appDao();
            categories = dao.getAllCategories();
            List<String> categoryNames = new ArrayList<>();
            categoryNames.add("Todas"); // Opción por defecto
            for (Category cat : categories) {
                categoryNames.add(cat.name);
            }
            runOnUiThread(() -> {
                ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
                categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spCategory.setAdapter(categoryAdapter);
            });
        }).start();
    }

    private void loadTransactions(String type, String category, String startDate, String endDate) {
        new Thread(() -> {
            AppDao dao = MyApplication.getDatabase().appDao();
            List<Transaction> transactions;
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                transactions = dao.getTransactionsByDateRange(startDate, endDate);
            } else {
                transactions = dao.getAllTransactions();
            }
            if (type != null) {
                transactions = transactions.stream().filter(t -> t.type.equals(type)).collect(Collectors.toList());
            }
            if (category != null && !"Todas".equals(category)) {
                transactions = transactions.stream().filter(t -> t.category.equals(category)).collect(Collectors.toList());
            }
            final List<Transaction> finalTransactions = transactions;
            runOnUiThread(() -> {
                if (adapter == null) {
                    adapter = new TransactionAdapter(finalTransactions, transaction -> {
                        Intent intent = new Intent(TransactionsActivity.this, FormActivity.class);
                        intent.putExtra("transaction",  transaction);
                        startActivity(intent);
                    });
                    rvTransactions.setAdapter(adapter);
                } else {
                    adapter.updateList(finalTransactions);
                }
                if (finalTransactions.isEmpty()) {
                    Toast.makeText(this, "No hay transacciones", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            calendar.set(selectedYear, selectedMonth, selectedDay);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            editText.setText(sdf.format(calendar.getTime()));
        }, year, month, day);
        datePickerDialog.show();
    }
}