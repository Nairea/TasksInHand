package com.example.tasksinhandprototype;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import com.example.tasksinhandprototype.reminders.ReminderScheduler;
import com.example.tasksinhandprototype.data.TaskRepository;

public class TasksApp extends Application {

    public static final String CHANNEL_ID = "tasks_in_hand_reminders";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        //cleans up past due tasks that passed their date while app was closed/sleeping.
        new TaskRepository(this).rollOverdueRecurring();
        //makes every app launch double check the flag here.
        ReminderScheduler.scheduleDaily(this);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Task reminders", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Daily nudge about tasks coming due.");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}