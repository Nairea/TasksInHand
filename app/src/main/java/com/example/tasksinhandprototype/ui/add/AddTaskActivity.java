package com.example.tasksinhandprototype.ui.add;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tasksinhandprototype.data.Task;
import com.example.tasksinhandprototype.data.TaskRepository;
import com.example.tasksinhandprototype.databinding.ActivityAddTaskBinding;
import com.example.tasksinhandprototype.data.DateUtilities;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    //pass this in as an intent extra to open the screen in edit mode for an existing task.
    public static final String EXTRA_TASK_ID = "extra_task_id";

    private ActivityAddTaskBinding binding;
    private long dueDate;
    private TaskRepository repo;

    //null while adding a new task; populated with the existing row once loaded in edit mode.
    private Task editingTask;
    private boolean editMode;

    private static final String[] CATEGORIES =
            {"School", "Home", "Work", "Personal", "Health", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repo = new TaskRepository(this);

        //back button will close the screen
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        //fill category drop down.
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, CATEGORIES);
        binding.categorySpinner.setAdapter(catAdapter);

        //tap button to open date/time pickers.
        dueDate = DateUtilities.endOfToday();
        updateDateLabel();
        updateTimeLabel();
        binding.dueDateButton.setOnClickListener(v -> pickDate());
        binding.dueTimeButton.setOnClickListener(v -> pickTime());

        //show repeat text is recurring is selected.
        binding.typeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean recurring = checkedId == binding.typeRecurring.getId();
            binding.recurrenceLayout.setVisibility(recurring ? View.VISIBLE : View.GONE);
        });
        binding.typeOneOff.setChecked(true);

        binding.saveButton.setOnClickListener(v -> save());
        binding.deleteButton.setOnClickListener(v -> confirmDelete());

        long taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);
        editMode = taskId != -1;
        if (editMode) {
            binding.toolbar.setTitle("Edit task");
            binding.saveButton.setText("Save changes");
            binding.deleteButton.setVisibility(View.VISIBLE);
            //fields start disabled-looking until the task loads in, avoids saving blank data if tapped too fast.
            binding.saveButton.setEnabled(false);
            repo.getById(taskId, this::populateFromTask);
        } else {
            binding.toolbar.setTitle("New task");
        }
    }

    //fills every field with the existing task's data once it's loaded from the db.
    private void populateFromTask(Task task) {
        if (task == null) {
            Toast.makeText(this, "That task no longer exists", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        editingTask = task;

        binding.titleInput.setText(task.title);

        int catIndex = 0;
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(task.category)) {
                catIndex = i;
                break;
            }
        }
        binding.categorySpinner.setSelection(catIndex);

        switch (task.priority) {
            case Task.PRIORITY_HIGH:   binding.priorityHigh.setChecked(true); break;
            case Task.PRIORITY_MEDIUM: binding.priorityMedium.setChecked(true); break;
            default:                   binding.priorityLow.setChecked(true); break;
        }

        switch (task.type) {
            case Task.TYPE_RECURRING:
                binding.typeRecurring.setChecked(true);
                binding.recurrenceLayout.setVisibility(View.VISIBLE);
                binding.recurrenceInput.setText(String.valueOf(task.recurrenceDays));
                break;
            case Task.TYPE_LONG_TERM:
                binding.typeLongTerm.setChecked(true);
                break;
            default:
                binding.typeOneOff.setChecked(true);
                break;
        }

        dueDate = task.dueDate;
        updateDateLabel();
        updateTimeLabel();

        binding.saveButton.setEnabled(true);
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dueDate);
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.setTimeInMillis(dueDate);
            picked.set(year, month, day);
            dueDate = picked.getTimeInMillis();
            updateDateLabel();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void pickTime() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dueDate);
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            Calendar picked = Calendar.getInstance();
            picked.setTimeInMillis(dueDate);
            picked.set(Calendar.HOUR_OF_DAY, hourOfDay);
            picked.set(Calendar.MINUTE, minute);
            picked.set(Calendar.SECOND, 0);
            picked.set(Calendar.MILLISECOND, 0);
            dueDate = picked.getTimeInMillis();
            updateTimeLabel();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false);
        dialog.show();
    }

    private void updateDateLabel() {
        binding.dueDateButton.setText("Due: " + DateUtilities.formatDue(dueDate));
    }

    private void updateTimeLabel() {
        String time = new SimpleDateFormat("h:mm a", Locale.getDefault())
                .format(new java.util.Date(dueDate));
        binding.dueTimeButton.setText("Time: " + time);
    }

    private int selectedPriority() {
        int id = binding.priorityGroup.getCheckedRadioButtonId();
        if (id == binding.priorityHigh.getId()) return Task.PRIORITY_HIGH;
        if (id == binding.priorityMedium.getId()) return Task.PRIORITY_MEDIUM;
        return Task.PRIORITY_LOW;
    }

    private int selectedType() {
        int id = binding.typeGroup.getCheckedRadioButtonId();
        if (id == binding.typeRecurring.getId()) return Task.TYPE_RECURRING;
        if (id == binding.typeLongTerm.getId()) return Task.TYPE_LONG_TERM;
        return Task.TYPE_ONE_OFF;
    }

    private void save() {
        String title = binding.titleInput.getText().toString().trim();
        if (title.isEmpty()) {
            binding.titleInput.setError("Give your task a name");
            return;
        }

        int type = selectedType();
        int recurrenceDays = 0;
        if (type == Task.TYPE_RECURRING) {
            recurrenceDays = parseRecurrence();
            if (recurrenceDays <= 0) {
                binding.recurrenceInput.setError("Enter a number of days");
                return;
            }
        }

        //editing an existing task: update it in place so id, streak, and stats survive.
        if (editMode && editingTask != null) {
            editingTask.title = title;
            editingTask.category = (String) binding.categorySpinner.getSelectedItem();
            editingTask.priority = selectedPriority();
            editingTask.type = type;
            editingTask.dueDate = dueDate;
            editingTask.recurrenceDays = type == Task.TYPE_RECURRING ? recurrenceDays : editingTask.recurrenceDays;
            repo.update(editingTask);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Task t = new Task();
        t.title = title;
        t.category = (String) binding.categorySpinner.getSelectedItem();
        t.priority = selectedPriority();
        t.type = type;
        t.dueDate = dueDate;
        t.createdAt = System.currentTimeMillis();
        if (type == Task.TYPE_RECURRING) t.recurrenceDays = recurrenceDays;

        repo.insert(t);
        Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        if (editingTask == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete task")
                .setMessage("Delete \u201C" + editingTask.title + "\u201D? This can't be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    repo.delete(editingTask);
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int parseRecurrence() {
        try {
            return Integer.parseInt(binding.recurrenceInput.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
