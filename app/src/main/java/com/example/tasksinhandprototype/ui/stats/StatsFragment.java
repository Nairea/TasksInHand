package com.example.tasksinhandprototype.ui.stats;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tasksinhandprototype.data.CategoryCount;
import com.example.tasksinhandprototype.databinding.FragmentStatsBinding;
import com.example.tasksinhandprototype.ui.TaskViewModel;
import com.example.tasksinhandprototype.data.DateUtilities;
import com.example.tasksinhandprototype.widget.BarChartView;

import java.util.ArrayList;
import java.util.List;

public class StatsFragment extends Fragment {

    private FragmentStatsBinding binding;
    private TaskViewModel viewModel;

    //collect live values then recalc the derived stats.
    private int completed = 0;
    private int missed = 0;
    private long earliest = 0;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        viewModel.totalCompleted().observe(getViewLifecycleOwner(), v -> {
            completed = v == null ? 0 : v;
            binding.taskCompletedValue.setText(String.valueOf(completed));
            renderRateAndAverage();
        });
        viewModel.totalMissed().observe(getViewLifecycleOwner(), v -> {
            missed = v == null ? 0 : v;
            renderRateAndAverage();
        });
        viewModel.earliestCreatedAt().observe(getViewLifecycleOwner(), v -> {
            earliest = v == null ? 0 : v;
            renderRateAndAverage();
        });
        viewModel.bestStreak().observe(getViewLifecycleOwner(), v ->
                binding.bestStreakValue.setText(String.valueOf(v == null ? 0 : v)));
        viewModel.completionsByCategory().observe(getViewLifecycleOwner(), this::renderCategories);

        binding.resetButton.setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Reset stats?")
                        .setMessage("This clears your streaks, completed counts, and missed counts. This can't be undone.")
                        .setPositiveButton("Reset", (d, w) -> viewModel.resetStats())
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    private void renderRateAndAverage() {
        int total = completed + missed;

        long now = System.currentTimeMillis();
        long days = earliest > 0
                ? Math.max(1, (now - earliest) / DateUtilities.DAY_MS + 1)
                : 1;
        binding.daysActiveValue.setText(String.valueOf(days));
    }

    private void renderCategories(List<CategoryCount> counts) {
        List<BarChartView.Bar> bars = new ArrayList<>();
        CategoryCount best = null;
        if (counts != null) {
            for (CategoryCount c : counts) {
                if (c.total > 0) {
                    bars.add(new BarChartView.Bar(c.category == null ? "Other" : c.category, c.total));
                    if (best == null || c.total > best.total) {
                        best = c;
                    }
                }
            }
        }
        binding.categoryChart.setData(bars);
        binding.bestCategoryValue.setText(best == null ? "\u2014" : best.category);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}