package com.example.tasksinhandprototype.data;

import com.example.tasksinhandprototype.data.DateUtilities;


//this class is just here to feed in some basic starter tasks on launch so the user doesnt feel like its empty
//otherwise its a useless class and could be removed with nothing breaking im pretty sure.
public final class SeedData {
    private SeedData() {}

    public static void seed(TaskDao dao) {
        add(dao, "Drink water", "Health", Task.PRIORITY_MEDIUM, Task.TYPE_RECURRING,
                DateUtilities.endOfToday(), 1);
        add(dao, "Tidy your room", "Home", Task.PRIORITY_LOW, Task.TYPE_RECURRING,
                DateUtilities.daysFromNow(2), 3);
        add(dao, "Take out the trash", "Home", Task.PRIORITY_MEDIUM, Task.TYPE_RECURRING,
                DateUtilities.daysFromNow(1), 7);
        add(dao, "Check homework / deadlines", "School", Task.PRIORITY_HIGH, Task.TYPE_RECURRING,
                DateUtilities.endOfToday(), 1);
        add(dao, "Review weekly goals", "Personal", Task.PRIORITY_MEDIUM, Task.TYPE_LONG_TERM,
                DateUtilities.daysFromNow(7), 0);
    }

    //helper method to prevent us having to do all this 5 times above or w/e.
    private static void add(TaskDao dao, String title, String category, int priority,
                            int type, long dueDate, int recurrenceDays) {
        Task t = new Task();
        t.title = title;
        t.category = category;
        t.priority = priority;
        t.type = type;
        t.dueDate = dueDate;
        t.recurrenceDays = recurrenceDays;
        t.createdAt = System.currentTimeMillis();
        dao.insert(t);
    }
}
