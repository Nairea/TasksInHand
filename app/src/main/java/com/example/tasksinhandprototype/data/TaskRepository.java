package com.example.tasksinhandprototype.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.tasksinhandprototype.data.DateUtilities;

import java.util.List;

public class TaskRepository {
    //a callback so the repository can report a result back to ui
    public interface CompletionListener {
        void onCompleted(int newStreak);
    }

    private final TaskDao dao;

    //a handler which is tied to main thread, pops results back over to the ui
    private final Handler main = new Handler(Looper.getMainLooper());

    public TaskRepository(Context context) {
        this.dao = AppDatabase.get(context).taskDao();
    }

    //lets the ViewModel reach the read queries directly.
    public TaskDao dao() {
        return dao;
    }

    //callback for a one-shot task lookup by id (used by the edit screen).
    public interface TaskLoadListener {
        void onLoaded(Task task);
    }

    public void getById(long id, TaskLoadListener listener) {
        AppDatabase.IO.execute(() -> {
            Task t = dao.getById(id);
            main.post(() -> {
                if (listener != null) listener.onLoaded(t);
            });
        });
    }

    //pushes task in
    public void insert(Task task) {
        if (task.createdAt == 0) task.createdAt = System.currentTimeMillis();
        AppDatabase.IO.execute(() -> dao.insert(task));
    }

    public void update(Task task) {
        AppDatabase.IO.execute(() -> dao.update(task));
    }

    public void delete(Task task) {
        AppDatabase.IO.execute(() -> dao.delete(task));
    }

    //completes a task, applies the given rule for its task type.
    public void complete(Task task, CompletionListener listener) {
        AppDatabase.IO.execute(() -> {
            long now = System.currentTimeMillis();
            int resultingStreak = 0;

            task.lastCompletedAt = now;
            task.timesCompleted += 1;

            switch (task.type) {
                //if its a one off, its gone, poof.
                case Task.TYPE_ONE_OFF:
                    dao.delete(task);
                    break;
                //marks done, but keeps the task around.
                case Task.TYPE_LONG_TERM:
                    task.completed = true;
                    dao.update(task);
                    break;
                //this is the one that feeds the streak machine.
                //if done, it updates it to the new date and updates streak count stuff.
                case Task.TYPE_RECURRING:
                default:
                    boolean onTime = now <= task.dueDate + DateUtilities.DAY_MS;
                    task.streak = onTime ? task.streak + 1 : 1;
                    if (task.streak > task.bestStreak) task.bestStreak = task.streak;
                    int interval = Math.max(1, task.recurrenceDays);
                    task.dueDate = DateUtilities.nextOccurrence(task.dueDate, interval, now);
                    task.completed = false;
                    resultingStreak = task.streak;
                    dao.update(task);
                    break;
            }

            final int streakForUi = resultingStreak;
            //pushes back to the UI.
            if (listener != null) {
                main.post(() -> listener.onCompleted(streakForUi));
            }
        });
    }

    //wipes stat fields (completed/missed counts, streaks) back to zero.
    public void resetStats() {
        AppDatabase.IO.execute(dao::resetStats);
    }

    //on app start it will count missed tasks and roll the due dates forward as needed.
    public void rollOverdueRecurring() {
        AppDatabase.IO.execute(() -> {
            long now = System.currentTimeMillis();
            List<Task> recurring = dao.getRecurringSync();
            for (Task t : recurring) {
                int interval = Math.max(1, t.recurrenceDays);
                long intervalMs = interval * DateUtilities.DAY_MS;
                boolean changed = false;
                int guard = 0;
                //only count a miss once a whole time interval has passed the due date.
                while (t.dueDate + intervalMs < now && guard < 1000) {
                    t.timesMissed += 1;
                    t.streak = 0;
                    t.dueDate += intervalMs;
                    changed = true;
                    guard++;
                }
                if (changed) dao.update(t);
            }
        });
    }
}