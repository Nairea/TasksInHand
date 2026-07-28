package com.example.tasksinhandprototype.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Task.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    //room generates the body of TaskDao
    public abstract TaskDao taskDao();
    //volatile was a new one, it tells the JVM to make sure that values come from
    //computer memory and not a CPU cache. keeps things clean in multithreading.
    private static volatile AppDatabase INSTANCE;

    //creates a background thread for the wb writes to run on.
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();

    //wont lie, did some google fu here, but im pretty sure this makes sure that we only end up with one instance
    //and then builds/reads the sqlite file name once that instance is established.
    //it works, and its magic so i hope my understanding is correct on that one.
    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "tasks_in_hand.db")
                            .addCallback(SEED_CALLBACK)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    //this one just runs one time when the DB is created.
    private static final Callback SEED_CALLBACK = new Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            IO.execute(() -> {
                if (INSTANCE != null) SeedData.seed(INSTANCE.taskDao());
            });
        }
    };
}
