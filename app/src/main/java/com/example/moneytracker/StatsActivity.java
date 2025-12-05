package com.example.moneytracker;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.moneytracker.MyApplication;
import com.example.moneytracker.R;
import com.example.moneytracker.AppDao;
import com.example.moneytracker.CategoryStats;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class StatsActivity extends AppCompatActivity {
    private PieChart pieChart;
    private TextView tvAverageDaily, tvExpensesByCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        pieChart = findViewById(R.id.pie_chart);
        tvAverageDaily = findViewById(R.id.tv_average_daily);
        tvExpensesByCategory = findViewById(R.id.tv_expenses_by_category);

        new Thread(() -> {
            AppDao dao = MyApplication.getDatabase().appDao();
            List<CategoryStats> stats = dao.getExpenseStatsByCategory();
            double totalExpenses = dao.getSumByType("GASTO");
            double averageExpense = dao.getAverageExpense();


            int daysInPeriod = calculateDaysInCurrentPeriod();
            double averageDaily = (daysInPeriod > 0) ? totalExpenses / daysInPeriod : 0;


            List<PieEntry> entries = new ArrayList<>();
            StringBuilder expensesText = new StringBuilder("Gastos por categoría:\n");
            for (CategoryStats stat : stats) {
                float percentage = (float) ((stat.total / totalExpenses) * 100);
                entries.add(new PieEntry((float) stat.total, stat.category + " (" + String.format("%.1f%%", percentage) + ")"));
                expensesText.append(stat.category).append(": $").append(stat.total).append(" (").append(String.format("%.1f%%", percentage)).append(")\n");
            }

            runOnUiThread(() -> {

                PieDataSet dataSet = new PieDataSet(entries, "Gastos por Categoría");
                dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
                PieData data = new PieData(dataSet);
                data.setValueTextSize(12f); // Muestra valores en gráfico
                pieChart.setData(data);
                pieChart.setUsePercentValues(true); // Muestra % en gráfico
                pieChart.invalidate();


                tvAverageDaily.setText("Promedio diario: $" + String.format("%.2f", averageDaily));


                tvExpensesByCategory.setText(expensesText.toString());

                if (stats.isEmpty()) {
                    tvExpensesByCategory.setText("No hay gastos registrados.");
                }
            });
        }).start();
    }

    private int calculateDaysInCurrentPeriod() {

        Calendar cal = Calendar.getInstance();
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }
}