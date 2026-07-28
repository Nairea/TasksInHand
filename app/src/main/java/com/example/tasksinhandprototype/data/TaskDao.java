package com.example.tasksinhandprototype.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

//DAO = Data access object
//cool little quirk of gradle which took me a second to wrap my head around,
//functionally the engine under the hood builds the operations and we just
//declare what we want. live lists return data back to its call any time changes happen.
//the queries below define what SQL query to run when called by the following method.
//ex: getById(long id) below returns the results from the query above it.
@Dao
public interface TaskDao {

    //standard sql queries. no definition needed.
    @Insert long insert(Task task);
    @Update void update(Task task);
    @Delete void delete(Task task);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    Task getById(long id);

    //below this are liveList calls which cause auto-updates in the UI.
    @Query("SELECT * FROM tasks WHERE completed = 0 AND dueDate <= :cutoff " +
            "ORDER BY dueDate ASC, priority DESC")
    LiveData<List<Task>> getImpending(long cutoff);

    @Query("SELECT * FROM tasks WHERE type = " + Task.TYPE_ONE_OFF +
            " AND completed = 0 ORDER BY dueDate ASC, priority DESC")
    LiveData<List<Task>> getOneOff();

    @Query("SELECT * FROM tasks WHERE type = " + Task.TYPE_RECURRING +
            " ORDER BY dueDate ASC, priority DESC")
    LiveData<List<Task>> getRecurring();

    //below this are one-off snapshots of the queries (for non ui background things)
    @Query("SELECT * FROM tasks WHERE completed = 0 AND dueDate <= :cutoff ORDER BY dueDate ASC")
    List<Task> getImpendingSync(long cutoff);

    @Query("SELECT * FROM tasks WHERE type = " + Task.TYPE_RECURRING)
    List<Task> getRecurringSync();

    //below this we use for stats aggregation.
    @Query("SELECT IFNULL(SUM(timesCompleted), 0) FROM tasks")
    LiveData<Integer> totalCompleted();

    @Query("SELECT IFNULL(SUM(timesMissed), 0) FROM tasks")
    LiveData<Integer> totalMissed();

    @Query("SELECT IFNULL(MAX(bestStreak), 0) FROM tasks")
    LiveData<Integer> bestStreak();

    @Query("SELECT IFNULL(MIN(createdAt), 0) FROM tasks WHERE createdAt > 0")
    LiveData<Long> earliestCreatedAt();

    @Query("SELECT category, IFNULL(SUM(timesCompleted), 0) AS total FROM tasks " +
            "GROUP BY category ORDER BY total DESC")
    LiveData<List<CategoryCount>> completionsByCategory();

    //wipes all stat-tracking fields back to zero, used by the reset stats button.
    @Query("UPDATE tasks SET timesCompleted = 0, timesMissed = 0, streak = 0, bestStreak = 0")
    void resetStats();
}