package com.example.moneytracker;
import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.moneytracker.Category;
import com.example.moneytracker.Transaction;

@Database(entities = {Category.class, Transaction.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract AppDao appDao();
}