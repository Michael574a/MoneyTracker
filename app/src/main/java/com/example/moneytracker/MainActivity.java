package com.example.moneytracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    private TextView tvIncome, tvExpense, tvBalance, tvAvailable, tvDaysLeft,etName;
    private ProgressBar pbBudget;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        tvIncome = findViewById(R.id.tv_income);
        tvExpense = findViewById(R.id.tv_expense);
        tvBalance = findViewById(R.id.tv_balance);
        tvAvailable = findViewById(R.id.tv_available);
        tvDaysLeft = findViewById(R.id.tv_days_left);
        pbBudget = findViewById(R.id.pb_budget);
        etName=findViewById(R.id.et_name);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        float budget = prefs.getFloat("budget", 0);
        int monthStartDay = prefs.getInt("month_start_day", 1);
        etName.setText(prefs.getString("name", ""));

        Calendar cal = Calendar.getInstance();
        String startDate = getStartDate(monthStartDay, cal);
        String endDate = getEndDate(monthStartDay, cal);

        new Thread(() -> {
            AppDao dao = MyApplication.getDatabase().appDao();
            double income = dao.getSumByType("INGRESO");
            double expense = dao.getSumByType("GASTO");
            double balance = income - expense;
            double available = budget - expense;
            int progress = (int) ((expense / budget) * 100);

            runOnUiThread(() -> {
                tvIncome.setText(String.valueOf(income));
                tvExpense.setText(String.valueOf(expense));
                tvBalance.setText(String.valueOf(balance));
                tvAvailable.setText(String.valueOf(available));
                pbBudget.setProgress(progress);
                if (expense > 0.8 * budget) {
                    Toast.makeText(this, "Alerta: Superaste el 80% del presupuesto", Toast.LENGTH_LONG).show();
                }
                long daysLeft = calculateDaysLeft(endDate);
                tvDaysLeft.setText(String.valueOf(daysLeft));
            });
        }).start();

        findViewById(R.id.btn_transactions).setOnClickListener(v -> startActivity(new Intent(this, TransactionsActivity.class)));
        findViewById(R.id.btn_stats).setOnClickListener(v -> startActivity(new Intent(this, StatsActivity.class)));
        findViewById(R.id.btn_settings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.btn_add_transaction).setOnClickListener(v -> startActivity(new Intent(this, FormActivity.class)));
    }

    private String getStartDate(int day, Calendar cal) {
        if (cal.get(Calendar.DAY_OF_MONTH) < day) {
            cal.add(Calendar.MONTH, -1);
        }
        cal.set(Calendar.DAY_OF_MONTH, day);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    private String getEndDate(int day, Calendar cal) {
        cal.add(Calendar.MONTH, 1);
        cal.set(Calendar.DAY_OF_MONTH, day - 1);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    private long calculateDaysLeft(String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date today = new Date();
            Date end = sdf.parse(endDate);

            if (end != null && end.after(today)) {
                long diffInMillis = end.getTime() - today.getTime();
                return TimeUnit.MILLISECONDS.toDays(diffInMillis)+1; // Convierte a días
            } else {
                return 0;
            }
        } catch (ParseException e) {
            Log.e("MainActivity", "Error parseando fecha: " + e.getMessage());
            return 0;
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        float budget = prefs.getFloat("budget", 0);
        int monthStartDay = prefs.getInt("month_start_day", 1);
        etName.setText(prefs.getString("name", ""));

        Calendar cal = Calendar.getInstance();
        String startDate = getStartDate(monthStartDay, cal);
        String endDate = getEndDate(monthStartDay, cal);

        new Thread(() -> {
            AppDao dao = MyApplication.getDatabase().appDao();
            double income = dao.getSumByType("INGRESO");
            double expense = dao.getSumByType("GASTO");
            double balance = income - expense;
            double available = budget - expense;
            int progress = (int) ((expense / budget) * 100);

            runOnUiThread(() -> {
                tvIncome.setText(String.valueOf(income));
                tvExpense.setText(String.valueOf(expense));
                tvBalance.setText(String.valueOf(balance));
                tvAvailable.setText(String.valueOf(available));
                pbBudget.setProgress(progress);

                if (expense > 0.8 * budget) {
                    Toast.makeText(this, "Alerta: Superaste el 80% del presupuesto", Toast.LENGTH_LONG).show();
                }

                long daysLeft = calculateDaysLeft(endDate);
                tvDaysLeft.setText(String.valueOf(daysLeft));
            });
        }).start();
    }
}