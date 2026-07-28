package com.example.tasksinhandprototype.reminders;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.tasksinhandprototype.R;
import com.example.tasksinhandprototype.TasksApp;
import com.example.tasksinhandprototype.data.AppDatabase;
import com.example.tasksinhandprototype.data.Task;
import com.example.tasksinhandprototype.data.TaskDao;
import com.example.tasksinhandprototype.ui.MainActivity;
import com.example.tasksinhandprototype.data.DateUtilities;

import java.util.List;

public class ReminderReceiver extends BroadcastReceiver {

    private static final int NOTIFICATION_ID = 42;

    @Override
    public void onReceive(Context context, Intent intent) {
        Context app = context.getApplicationContext();
        final PendingResult result = goAsync();

        AppDatabase.IO.execute(() -> {
            try {
                TaskDao dao = AppDatabase.get(app).taskDao();
                long cutoff = DateUtilities.cutoffFor(1);
                List<Task> pending = dao.getImpendingSync(cutoff);
                if (!pending.isEmpty()) {
                    postDigest(app, pending);
                }
            } finally {
                result.finish();
            }
        });
    }

    private void postDigest(Context context, List<Task> pending) {
        int count = pending.size();
        String title = count == 1
                ? "1 task needs your attention"
                : count + " tasks need your attention";

        StringBuilder body = new StringBuilder();
        int shown = Math.min(count, 4);
        for (int i = 0; i < shown; i++) {
            Task t = pending.get(i);
            body.append("\u2022 ").append(t.title)
                    .append(" (").append(DateUtilities.formatDue(t.dueDate)).append(")\n");
        }
        if (count > shown) body.append("\u2026and ").append(count - shown).append(" more");

        // Tapping the notification opens the app.
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, open, flags);

        Notification notification = new NotificationCompat.Builder(context, TasksApp.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_check)
                .setContentTitle(title)
                .setContentText("Tap to see what's coming up.")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body.toString().trim()))
                //dismisses when tapped.
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(contentIntent)
                .build();

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            try {
                nm.notify(NOTIFICATION_ID, notification);
            } catch (SecurityException ignored) {
                //todo: some kinda alerting/logging
            }
        }
    }
}