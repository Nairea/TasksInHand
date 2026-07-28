package com.example.tasksinhandprototype.ui.list;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import com.example.tasksinhandprototype.R;
import com.example.tasksinhandprototype.data.Task;
import com.example.tasksinhandprototype.databinding.FragmentTaskListBinding;
import com.example.tasksinhandprototype.ui.TaskViewModel;
import com.example.tasksinhandprototype.ui.add.AddTaskActivity;
import com.example.tasksinhandprototype.util.SoundFx;

import java.util.List;

public abstract class TaskListFragment extends Fragment implements TaskAdapter.Listener {

    protected FragmentTaskListBinding binding;
    protected TaskViewModel viewModel;
    protected TaskAdapter adapter;

    //subclasses will fill these blanks in where needed.
    protected abstract LiveData<List<Task>> source();
    protected boolean showStreak() { return false; }
    protected boolean showFilter() { return false; }
    protected abstract String emptyMessage();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTaskListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        adapter = new TaskAdapter(this, showStreak());
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);
        binding.recycler.setItemAnimator(null);
        binding.emptyText.setText(emptyMessage());

        if (showFilter()) {
            binding.filterScroll.setVisibility(View.VISIBLE);
            binding.filterGroup.check(filterIdToChipId(viewModel.getFilterIndex()));
            binding.filterGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.isEmpty()) return;
                viewModel.setFilterIndex(chipIdToFilterId(checkedIds.get(0)));
            });
        } else {
            binding.filterScroll.setVisibility(View.GONE);
        }

        source().observe(getViewLifecycleOwner(), this::submit);
    }

    private void submit(List<Task> tasks) {
        //pins the "camera" so the task completion doesnt autoscroll the window. this was a pain to figure out.
        LinearLayoutManager lm = (LinearLayoutManager) binding.recycler.getLayoutManager();
        int anchorPos = RecyclerView.NO_POSITION, anchorOffset = 0;
        if (lm != null) {
            anchorPos = lm.findFirstVisibleItemPosition();
            if (anchorPos != RecyclerView.NO_POSITION) {
                View top = lm.findViewByPosition(anchorPos);
                if (top != null) anchorOffset = top.getTop() - binding.recycler.getPaddingTop();
            }
        }
        final int fPos = anchorPos, fOffset = anchorOffset;
        adapter.submitList(tasks, () -> {
            if (binding == null || lm == null || fPos == RecyclerView.NO_POSITION) return;
            int target = Math.min(fPos, Math.max(0, adapter.getItemCount() - 1));
            lm.scrollToPositionWithOffset(target, fOffset);
        });

        boolean empty = tasks == null || tasks.isEmpty();
        binding.emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onComplete(Task task) {
        viewModel.complete(task, streak -> celebrate(streak));
    }

    @Override
    public void onDelete(Task task) {
        viewModel.delete(task);
        Snackbar.make(binding.getRoot(), "Deleted \u201C" + task.title + "\u201D", Snackbar.LENGTH_LONG)
                .setAction("Undo", v -> viewModel.insert(task))
                .show();
    }

    @Override
    public void onEdit(Task task) {
        Intent intent = new Intent(requireContext(), AddTaskActivity.class);
        intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, task.id);
        startActivity(intent);
    }

    private void celebrate(int streak) {
        if (binding == null) return;
        binding.confetti.burst(streak);
        SoundFx.playComplete(streak);
        if (streak >= 2) {
            Toast.makeText(requireContext(),
                    "\uD83D\uDD25 " + streak + " in a row!", Toast.LENGTH_SHORT).show();
        }
    }

    //chips are weird android related id's used under the hood. these two methods convert it back and forth from
    //int to chip id. more magic tbh. google is my friend.
    private int filterIdToChipId(int index) {
        switch (index) {
            case 0: return R.id.chip_today;
            case 2: return R.id.chip_week;
            case 3: return R.id.chip_month;
            default: return R.id.chip_three_days;
        }
    }
    private int chipIdToFilterId(int chipId) {
        if (chipId == R.id.chip_today) return 0;
        if (chipId == R.id.chip_week)  return 2;
        if (chipId == R.id.chip_month) return 3;
        return 1;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}