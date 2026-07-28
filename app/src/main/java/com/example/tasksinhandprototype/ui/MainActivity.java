package com.example.tasksinhandprototype.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.content.Intent;
import com.example.tasksinhandprototype.ui.add.AddTaskActivity;
import com.example.tasksinhandprototype.ui.stats.StatsFragment;
import com.example.tasksinhandprototype.R;
import com.example.tasksinhandprototype.databinding.ActivityMainBinding;
import com.example.tasksinhandprototype.ui.list.ImpendingFragment;
import com.example.tasksinhandprototype.ui.list.OneOffFragment;
import com.example.tasksinhandprototype.ui.list.RecurringFragment;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> { /*If denied, reminders just stay silent.*/ });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //builds views from xml here
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        if (savedInstanceState == null) {
            show(new ImpendingFragment(), "Impending");
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_impending) show(new ImpendingFragment(), "Impending");
            else if (id == R.id.nav_oneoff) show(new OneOffFragment(), "One-off");
            else if (id == R.id.nav_recurring) show(new RecurringFragment(), "Recurring");
            else if (id == R.id.nav_stats) show(new StatsFragment(), "Your stats");
            return true;
        });

        binding.fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));

        maybeAskNotificationPermission();
    }

    private void maybeAskNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {   // Android 13+
            boolean granted = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            if (!granted) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    //helper method.
    private void show(@NonNull Fragment fragment, String title) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(title);
    }
}