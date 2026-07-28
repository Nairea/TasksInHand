package com.example.tasksinhandprototype.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.tasksinhandprototype.data.CategoryCount;
import com.example.tasksinhandprototype.data.Task;
import com.example.tasksinhandprototype.data.TaskRepository;
import com.example.tasksinhandprototype.data.DateUtilities;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repo;

    //sets due soon filter on the "impending tasks" list to the default 3 days.
    private final MutableLiveData<Integer> filterIndex = new MutableLiveData<>(1);

    //changes query for impending list if filter changes.
    private final LiveData<List<Task>> impending;

    public TaskViewModel(@NonNull Application app) {
        super(app);
        repo = new TaskRepository(app);
        impending = Transformations.switchMap(filterIndex,
                idx -> repo.dao().getImpending(DateUtilities.cutoffFor(idx)));
    }

    //filter controls for impending screen.
    public void setFilterIndex(int idx) { filterIndex.setValue(idx); }
    public int getFilterIndex() {
        Integer v = filterIndex.getValue();
        return v == null ? 1 : v;
    }

    //various task lists
    public LiveData<List<Task>> getImpending() { return impending; }
    public LiveData<List<Task>> getOneOff()    { return repo.dao().getOneOff(); }
    public LiveData<List<Task>> getRecurring() { return repo.dao().getRecurring(); }

    //write methods
    public void complete(Task task, TaskRepository.CompletionListener l) { repo.complete(task, l); }
    public void insert(Task task) { repo.insert(task); }
    public void delete(Task task) { repo.delete(task); }

    //stats methods
    public LiveData<Integer> totalCompleted() { return repo.dao().totalCompleted(); }
    public LiveData<Integer> totalMissed()    { return repo.dao().totalMissed(); }
    public LiveData<Integer> bestStreak()     { return repo.dao().bestStreak(); }
    public LiveData<Long> earliestCreatedAt() { return repo.dao().earliestCreatedAt(); }
    public LiveData<List<CategoryCount>> completionsByCategory() {
        return repo.dao().completionsByCategory();
    }
    public void resetStats() { repo.resetStats(); }
}