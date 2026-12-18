package com.example.studymate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle, etSubject, etDueDate, etDueTime;
    private Spinner spinnerPriority;
    private Button btnSaveTask;
    private DatabaseHelper dbHelper;
    private int userId = -1;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();

        // Get user ID from intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        android.util.Log.d("ADD_TASK", "User ID: " + userId);

        // Initialize views
        etTaskTitle = findViewById(R.id.et_task_title);
        etSubject = findViewById(R.id.et_subject);
        etDueDate = findViewById(R.id.et_due_date);
        etDueTime = findViewById(R.id.et_due_time);
        spinnerPriority = findViewById(R.id.spinner_priority);
        btnSaveTask = findViewById(R.id.btn_save_task);

        // Setup priority spinner
        setupPrioritySpinner();

        // Setup date and time pickers
        setupDateTimePickers();

        // Save task button
        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void setupPrioritySpinner() {
        String[] priorities = {"Low", "Medium", "High"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setSelection(1); // Default to Medium
    }

    private void setupDateTimePickers() {
        // Date picker
        etDueDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddTaskActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        etDueDate.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        // Time picker
        etDueTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    AddTaskActivity.this,
                    (view, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);

                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                        etDueTime.setText(timeFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            );
            timePickerDialog.show();
        });
    }

    private void saveTask() {
        // Get input values
        String title = etTaskTitle.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String dueTime = etDueTime.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();

        // Validation
        if (title.isEmpty()) {
            etTaskTitle.setError("Title is required");
            etTaskTitle.requestFocus();
            return;
        }

        if (subject.isEmpty()) {
            etSubject.setError("Subject is required");
            etSubject.requestFocus();
            return;
        }

        if (dueDate.isEmpty()) {
            etDueDate.setError("Due date is required");
            etDueDate.requestFocus();
            return;
        }

        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Debug logging
        android.util.Log.d("ADD_TASK", "Saving task - Title: " + title + ", Subject: " + subject +
                ", Date: " + dueDate + ", Time: " + dueTime + ", Priority: " + priority + ", UserID: " + userId);

        // Save to database
        boolean isAdded = dbHelper.addTask(title, subject, dueDate, dueTime, priority, userId);

        if (isAdded) {
            Toast.makeText(this, "Task added successfully!", Toast.LENGTH_SHORT).show();
            android.util.Log.d("ADD_TASK", "Task saved successfully");
            finish(); // Close activity and return to dashboard
        } else {
            Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
            android.util.Log.e("ADD_TASK", "Failed to save task");
        }
    }
}