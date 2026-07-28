package com.example.tasksinhandprototype.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

//task defined. due to use of Room in androidx this will automatically define a database table too
//each created object is basically just a row in that table.
//each property here is a column.
@Entity(tableName = "tasks")
public class Task {

    //task types, using finals to build it as enums basically.
    public static final int TYPE_ONE_OFF   = 0;
    public static final int TYPE_RECURRING = 1;
    public static final int TYPE_LONG_TERM = 2;

    //priority enums
    public static final int PRIORITY_LOW    = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH   = 2;

    //builds the id as the primary key in the table
    @PrimaryKey(autoGenerate = true)
    public long id;
    //task name
    public String title;
    public String category;
    public int priority;
    //what the user wants to categorize it under.
    public int type;
    public long dueDate;
    //time between repeats of tasks
    public int recurrenceDays;
    public boolean completed;
    public int streak;
    public int bestStreak;
    public long createdAt;
    public long lastCompletedAt;
    public int timesCompleted;
    public int timesMissed;

    public Task() {
        //Room requires a public no-argument constructor so it can create
        //task objects when reading rows for db.
    }

    //returns true if task not done, and due date has passed.
    public boolean isOverdue(long now) {
        return !completed && dueDate < now;
    }

    //converts enums to a string :)
    @NonNull
    public String priorityLabel() {
        switch (priority) {
            case PRIORITY_HIGH:   return "High";
            case PRIORITY_MEDIUM: return "Medium";
            default:              return "Low";
        }
    }
}