package com.example.tasksinhandprototype.reminders;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;


//resets alarms on phone boot. without this alarms would disappear forever once restarted.
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            ReminderScheduler.scheduleDaily(context.getApplicationContext());
        }
    }
}