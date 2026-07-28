package com.example.tasksinhandprototype.ui.list;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasksinhandprototype.data.Task;
import com.example.tasksinhandprototype.databinding.ItemTaskBinding;
import com.example.tasksinhandprototype.data.DateUtilities;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.VH> {

    //helps recycle tasks so rows are legible and clean.
    public interface Listener {
        void onComplete(Task task);
        void onDelete(Task task);
        void onEdit(Task task);
    }

    private static final int PRIORITY_LOW_COLOR  = 0xFF7F8C8D;
    private static final int PRIORITY_MED_COLOR  = 0xFFF39C12;
    private static final int PRIORITY_HIGH_COLOR = 0xFFE74C3C;
    private static final int OVERDUE_COLOR       = 0xFFE74C3C;
    private static final int NORMAL_DUE_COLOR    = 0xFF667077;

    private final Listener listener;
    private final boolean showStreak;

    public TaskAdapter(Listener listener, boolean showStreak) {
        super(DIFF);
        this.listener = listener;
        this.showStreak = showStreak;
    }

    //tells the list how to detect what changed between old and new data.
    private static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<Task>() {
        @Override public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.id == b.id;
        }
        @Override public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.title.equals(b.title) && a.dueDate == b.dueDate
                    && a.priority == b.priority && a.streak == b.streak
                    && a.completed == b.completed;
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding b = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position));
    }

    class VH extends RecyclerView.ViewHolder {
        final ItemTaskBinding b;
        VH(ItemTaskBinding b) { super(b.getRoot()); this.b = b; }

        void bind(Task t) {
            long now = System.currentTimeMillis();
            b.title.setText(t.title);
            b.category.setText(t.category);

            int pColor = t.priority == Task.PRIORITY_HIGH ? PRIORITY_HIGH_COLOR
                    : t.priority == Task.PRIORITY_MEDIUM ? PRIORITY_MED_COLOR
                    : PRIORITY_LOW_COLOR;
            b.priorityDot.getBackground().setTint(pColor);
            b.priorityLabel.setText(t.priorityLabel());
            b.priorityLabel.setTextColor(pColor);

            b.dueDate.setText(DateUtilities.formatDue(t.dueDate));
            b.dueDate.setTextColor(t.isOverdue(now) ? OVERDUE_COLOR : NORMAL_DUE_COLOR);

            if (showStreak && t.type == Task.TYPE_RECURRING && t.streak > 0) {
                b.streak.setVisibility(View.VISIBLE);
                //fire emoji + streak number
                b.streak.setText("\uD83D\uDD25 " + t.streak);
            } else {
                b.streak.setVisibility(View.GONE);
            }

            b.checkButton.setOnClickListener(v -> listener.onComplete(t));
            b.editButton.setOnClickListener(v -> listener.onEdit(t));
            b.getRoot().setOnLongClickListener(v -> { listener.onDelete(t); return true; });
        }
    }
}