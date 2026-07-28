package com.example.tasksinhandprototype.ui.list;

import androidx.lifecycle.LiveData;
import com.example.tasksinhandprototype.data.Task;
import java.util.List;

public class ImpendingFragment extends TaskListFragment {
    @Override protected LiveData<List<Task>> source() { return viewModel.getImpending(); }
    @Override protected boolean showStreak() { return true; }
    @Override protected boolean showFilter() { return true; }
    @Override protected String emptyMessage() {
        return "Nothing due in this window.\nEnjoy the breather \uD83C\uDF89";
    }
}