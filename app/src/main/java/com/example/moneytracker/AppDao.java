package com.example.moneytracker;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.moneytracker.Category;
import com.example.moneytracker.CategoryStats;
import com.example.moneytracker.Transaction;

import java.util.List;

@Dao
public interface AppDao {
    // Categories
    @Insert
    void insertCategory(Category category);

    @Update
    void updateCategory(Category category);

    @Delete
    void deleteCategory(Category category);

    @Query("SELECT * FROM categories")
    List<Category> getAllCategories();

    @Query("SELECT * FROM categories WHERE type = :type")
    List<Category> getCategoriesByType(String type);

    // Transactions
    @Insert
    void insertTransaction(Transaction transaction);

    @Update
    void updateTransaction(Transaction transaction);

    @Delete
    void deleteTransaction(Transaction transaction);

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    List<Transaction> getAllTransactions();

    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    List<Transaction> getTransactionsByDateRange(String startDate, String endDate);

    @Query("SELECT * FROM transactions WHERE category = :category")
    List<Transaction> getTransactionsByCategory(String category);

    // Estadísticas
    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type")
    double getSumByType(String type);

    @Query("SELECT AVG(amount) FROM transactions WHERE type = 'GASTO'")
    double getAverageExpense();

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'GASTO' GROUP BY category")
    List<CategoryStats> getExpenseStatsByCategory();

    // Para restablecer
    @Query("DELETE FROM transactions")
    void deleteAllTransactions();

    @Query("DELETE FROM categories")
    void deleteAllCategories();
}