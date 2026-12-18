package com.example.studymate;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SharedViewModel extends ViewModel {

    private final MutableLiveData<Date> selectedDate = new MutableLiveData<>();
    private final MutableLiveData<List<Task>> tasksForDate = new MutableLiveData<>();
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public LiveData<Date> getSelectedDate() {
        return selectedDate;
    }

    public void setDate(Date date) {
        selectedDate.setValue(date);
    }

    public LiveData<List<Task>> getTasksForDate() {
        return tasksForDate;
    }

    /**
     * Loads tasks for the given user and the currently selected date.
     * This method should be called by fragments when needed to update the task list.
     * @param dbHelper An instance of DatabaseHelper.
     * @param userId The ID of the currently logged-in user.
     */
    public void loadTasksForDate(DatabaseHelper dbHelper, int userId) {
        Date currentSelectedDate = selectedDate.getValue();
        if (currentSelectedDate != null && userId != -1) {
            String dateString = dbDateFormat.format(currentSelectedDate);
            List<Task> tasks = dbHelper.getTasksByDateString(userId, dateString);
            tasksForDate.setValue(tasks);
        } else {
            tasksForDate.setValue(null); // No date or user, no tasks
        }
    }
}