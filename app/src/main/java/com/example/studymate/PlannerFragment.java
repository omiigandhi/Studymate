package com.example.studymate;

import android.app.DatePickerDialog;
import android.widget.TextView;

import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlannerFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private RecyclerView rvTasksForDay;
    private TaskAdapter taskAdapter;
    private List<Task> dailyTaskList = new ArrayList<>(); // Renamed for clarity, holds tasks for selected date or upcoming
    private DatabaseHelper dbHelper;
    private int userId;
    private CalendarView calendarView;
    private FloatingActionButton fabAddTask; // Assuming you have a FAB to add tasks

    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Get the activity-scoped ViewModel
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        dbHelper = new DatabaseHelper(getContext());

        // Get userId from arguments (passed by DashboardActivity)
        if (getArguments() != null) {
            userId = getArguments().getInt("USER_ID", -1);
        } else {
            // Fallback: Try to get from Shared Preferences directly if arguments are null
            userId = requireActivity().getSharedPreferences("StudyMatePrefs", Context.MODE_PRIVATE).getInt("user_id", -1);
        }

        if (userId == -1) {
            Toast.makeText(getContext(), "Error: User ID not found for PlannerFragment", Toast.LENGTH_SHORT).show();
            // Handle error
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_planner, container, false);

        calendarView = view.findViewById(R.id.calendar_view);
        rvTasksForDay = view.findViewById(R.id.rv_tasks_for_day);


        // --- Setup Calendar Listener ---
        calendarView.setOnDateChangeListener((v, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);
            // Update the date in the ViewModel. This will trigger observers in ProgressFragment.
            sharedViewModel.setDate(calendar.getTime());
            // Immediately load tasks for the selected date in PlannerFragment's RecyclerView
            loadTasksForSelectedDate(calendar.getTime());
            Toast.makeText(getContext(), "Selected: " + dbDateFormat.format(calendar.getTime()), Toast.LENGTH_SHORT).show();
        });

        // Set initial date for calendar to today
        calendarView.setDate(Calendar.getInstance().getTimeInMillis(), false, true);

        setupRecyclerView();

        fabAddTask.setOnClickListener(v -> showAddTaskDialog());

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- OBSERVE TASK CHANGES ---
        // Observer for tasks related to the currently selected date.
        // This is primarily for the ProgressFragment but also useful if you want to show
        // today's tasks in Planner on initial load.
        sharedViewModel.getTasksForDate().observe(getViewLifecycleOwner(), tasks -> {
            // This observer is mainly for ProgressFragment.
            // For Planner, we call loadTasksForSelectedDate directly or getAllTasks for initial view.
        });

        // Load tasks for today initially in the Planner RecyclerView
        if (userId != -1) {
            loadTasksForSelectedDate(Calendar.getInstance().getTime());
            // Or if you want to show *all* upcoming tasks in planner
            // loadUpcomingPendingTasks();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the UI when fragment becomes visible
        // Ensure tasks are loaded for the current selected date and user
        if (userId != -1 && sharedViewModel.getSelectedDate().getValue() != null) {
            loadTasksForSelectedDate(sharedViewModel.getSelectedDate().getValue());
        } else if (userId != -1) {
            // If date isn't set, set it to today and then load tasks
            loadTasksForSelectedDate(Calendar.getInstance().getTime());
        }
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(getContext(), dailyTaskList, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onTaskDeleted() {
                // Refresh data after deletion
                // Reload tasks for the currently selected date
                Date selectedDate = sharedViewModel.getSelectedDate().getValue();
                if (selectedDate == null) selectedDate = Calendar.getInstance().getTime(); // Fallback
                loadTasksForSelectedDate(selectedDate);
                sharedViewModel.loadTasksForDate(dbHelper, userId); // Also update for ProgressFragment
            }
            @Override
            public void onTaskStatusChanged() {
                // Refresh data after status change
                Date selectedDate = sharedViewModel.getSelectedDate().getValue();
                if (selectedDate == null) selectedDate = Calendar.getInstance().getTime(); // Fallback
                loadTasksForSelectedDate(selectedDate);
                sharedViewModel.loadTasksForDate(dbHelper, userId); // Also update for ProgressFragment
            }

            @Override
            public void onTaskEdited(Task task) {
                showEditTaskDialog(task);
            }
        });
        rvTasksForDay.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTasksForDay.setAdapter(taskAdapter);
    }

    private void loadTasksForSelectedDate(Date date) {
        if (userId != -1) {
            String dateString = dbDateFormat.format(date);
            // In Planner, we want to show all tasks for the selected date
            List<Task> tasks = dbHelper.getTasksByDateString(userId, dateString);
            dailyTaskList.clear();
            dailyTaskList.addAll(tasks);
            taskAdapter.notifyDataSetChanged();
            if (tasks.isEmpty()) {
                Toast.makeText(getContext(), "No tasks for " + dateString, Toast.LENGTH_SHORT).show();
            }
        }
    }

    // New method to load all upcoming pending tasks for the Planner
    private void loadUpcomingPendingTasks() {
        if (userId != -1) {
            String currentDate = dbDateFormat.format(Calendar.getInstance().getTime());
            List<Task> tasks = dbHelper.getUpcomingPendingTasks(userId, currentDate);
            dailyTaskList.clear();
            dailyTaskList.addAll(tasks);
            taskAdapter.notifyDataSetChanged();
        }
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Add New Task");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.et_task_title);
        EditText etSubject = dialogView.findViewById(R.id.et_task_subject);
        TextView tvDate = dialogView.findViewById(R.id.tv_task_date);
        TextView tvTime = dialogView.findViewById(R.id.tv_task_time);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinner_task_priority);

        // Set up priority spinner
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        // Set initial date/time to current
        Calendar calendar = Calendar.getInstance();
        tvDate.setText(dbDateFormat.format(calendar.getTime()));
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        tvTime.setText(timeFormat.format(calendar.getTime()));

        // Date Picker
        tvDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        tvDate.setText(dbDateFormat.format(calendar.getTime()));
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        // Time Picker
        tvTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(),
                    (view, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        tvTime.setText(timeFormat.format(calendar.getTime()));
                    }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE),
                    DateFormat.is24HourFormat(requireContext()));
            timePickerDialog.show();
        });


        builder.setPositiveButton("Add", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String subject = etSubject.getText().toString().trim();
            String date = tvDate.getText().toString().trim();
            String time = tvTime.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();

            if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(requireContext(), "Title, Date, and Time cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addTask(title, subject, date, time, priority, userId);
            if (success) {
                Toast.makeText(requireContext(), "Task added successfully!", Toast.LENGTH_SHORT).show();
                // Refresh the task list for the current selected date
                try {
                    loadTasksForSelectedDate(dbDateFormat.parse(date));
                } catch (ParseException e) {
                    e.printStackTrace();
                    loadTasksForSelectedDate(Calendar.getInstance().getTime()); // Fallback to today
                }
                sharedViewModel.loadTasksForDate(dbHelper, userId); // Update for ProgressFragment
            } else {
                Toast.makeText(requireContext(), "Failed to add task.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditTaskDialog(Task task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit Task");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_task, null); // Reusing add task layout
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.et_task_title);
        EditText etSubject = dialogView.findViewById(R.id.et_task_subject);
        TextView tvDate = dialogView.findViewById(R.id.tv_task_date);
        TextView tvTime = dialogView.findViewById(R.id.tv_task_time);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinner_task_priority);

        // Pre-fill fields with existing task data
        etTitle.setText(task.getTitle());
        etSubject.setText(task.getSubject());
        tvDate.setText(task.getDate());
        tvTime.setText(task.getTime());

        // Set up priority spinner and select current priority
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);
        int spinnerPosition = priorityAdapter.getPosition(task.getPriority());
        spinnerPriority.setSelection(spinnerPosition);

        // Date Picker (similar to add task dialog)
        tvDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            try {
                calendar.setTime(dbDateFormat.parse(tvDate.getText().toString()));
            } catch (ParseException e) {
                e.printStackTrace();
            }
            DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        tvDate.setText(dbDateFormat.format(calendar.getTime()));
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        // Time Picker (similar to add task dialog)
        tvTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            try {
                calendar.setTime(timeFormat.parse(tvTime.getText().toString()));
            } catch (ParseException e) {
                e.printStackTrace();
            }
            TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(),
                    (view, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        tvTime.setText(timeFormat.format(calendar.getTime()));
                    }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE),
                    DateFormat.is24HourFormat(requireContext()));
            timePickerDialog.show();
        });

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newTitle = etTitle.getText().toString().trim();
            String newSubject = etSubject.getText().toString().trim();
            String newDate = tvDate.getText().toString().trim();
            String newTime = tvTime.getText().toString().trim();
            String newPriority = spinnerPriority.getSelectedItem().toString();

            if (newTitle.isEmpty() || newDate.isEmpty() || newTime.isEmpty()) {
                Toast.makeText(requireContext(), "Title, Date, and Time cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create a new Task object with updated data
            Task updatedTask = new Task(task.getId(), newTitle, newSubject, newDate, newTime, newPriority, task.isCompleted());
            updatedTask.setUserId(userId); // Ensure user ID is retained

            int rowsAffected = dbHelper.updateTask(updatedTask);
            if (rowsAffected > 0) {
                Toast.makeText(requireContext(), "Task updated successfully!", Toast.LENGTH_SHORT).show();
                // Refresh the task list for the current selected date
                try {
                    loadTasksForSelectedDate(dbDateFormat.parse(newDate));
                } catch (ParseException e) {
                    e.printStackTrace();
                    loadTasksForSelectedDate(Calendar.getInstance().getTime()); // Fallback
                }
                sharedViewModel.loadTasksForDate(dbHelper, userId); // Update for ProgressFragment
            } else {
                Toast.makeText(requireContext(), "Failed to update task or no changes made.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}