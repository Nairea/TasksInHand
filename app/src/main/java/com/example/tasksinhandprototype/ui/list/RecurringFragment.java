package com.example.tasksinhandprototype.ui.list;

import androidx.lifecycle.LiveData;
import com.example.tasksinhandprototype.data.Task;
import java.util.List;

public class RecurringFragment extends TaskListFragment {
    @Override protected LiveData<List<Task>> source() { return viewModel.getRecurring(); }
    @Override protected boolean showStreak() { return true; }
    @Override protected String emptyMessage() { return "No recurring tasks yet."; }
}