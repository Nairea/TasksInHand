package com.example.tasksinhandprototype.ui.list;

import androidx.lifecycle.LiveData;
import com.example.tasksinhandprototype.data.Task;
import java.util.List;

public class OneOffFragment extends TaskListFragment {
    @Override protected LiveData<List<Task>> source() { return viewModel.getOneOff(); }
    @Override protected String emptyMessage() { return "No one-off tasks. Add one with +"; }
}