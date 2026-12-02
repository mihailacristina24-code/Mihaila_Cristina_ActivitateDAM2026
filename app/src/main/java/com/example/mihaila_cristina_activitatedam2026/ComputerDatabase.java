package com.example.mihaila_cristina_activitatedam2026;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
@Database(entities = {Computer.class}, version = 1, exportSchema = false)
public abstract class ComputerDatabase extends RoomDatabase {
    public abstract ComputerDao computerDao();

    public static ComputerDatabase instance;

    public static synchronized ComputerDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    ComputerDatabase.class, "computere.db")
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}
