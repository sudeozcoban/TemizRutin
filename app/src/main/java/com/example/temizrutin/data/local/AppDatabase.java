package com.example.temizrutin.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {RoutineProduct.class, SensitiveIngredient.class},
        version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract RoutineDao routineDao();
    public abstract SensitiveIngredientDao sensitiveIngredientDao();

    private static volatile AppDatabase INSTANCE;

    // Yazma işlemleri (insert/delete) ana thread'de çalışamaz, bu havuzda çalışır
    public static final ExecutorService databaseExecutor =
            Executors.newFixedThreadPool(2);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "temizrutin.db").build();
                }
            }
        }
        return INSTANCE;
    }
}