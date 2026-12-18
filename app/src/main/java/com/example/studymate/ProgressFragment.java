package com.example.studymate;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private TextView tvCurrentDate, tvProgressPercentage, tvCompletedTasks, tvPendingTasks, tvTotalTasks;
    private ProgressBar progressBar;
    private DatabaseHelper dbHelper;
    private int userId;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Get the activity-scoped ViewModel
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(getContext());

        // Get userId from arguments (passed by DashboardActivity)
        if (getArguments() != null) {
            userId = getArguments().getInt("USER_ID", -1);
        } else {
            // Fallback: Try to get from Shared Preferences directly if arguments are null
            // This is less ideal as DashboardActivity should pass it.
            userId = requireActivity().getSharedPreferences("StudyMatePrefs", Context.MODE_PRIVATE).getInt("user_id", -1);
        }

        if (userId == -1) {
            // Handle error: user ID not found
            Toast.makeText(getContext(), "Error: User ID not found for ProgressFragment", Toast.LENGTH_SHORT).show();
            // You might want to navigate back to login or show an error state
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        // Initialize Views
        tvCurrentDate = view.findViewById(R.id.tv_current_date);
        tvProgressPercentage = view.findViewById(R.id.tv_progress_percentage);
        tvCompletedTasks = view.findViewById(R.id.tv_completed_tasks_count);
        tvPendingTasks = view.findViewById(R.id.tv_pending_tasks_count);
        tvTotalTasks = view.findViewById(R.id.tv_total_tasks_count);
        progressBar = view.findViewById(R.id.progress_bar_overall);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- OBSERVE DATA FROM VIEWMODEL ---

        // Observe date changes to update the date TextView
        sharedViewModel.getSelectedDate().observe(getViewLifecycleOwner(), date -> {
            if (date != null) {
                tvCurrentDate.setText(dateFormat.format(date));
                // When date changes, explicitly load tasks for that date using the correct userId
                sharedViewModel.loadTasksForDate(dbHelper, userId);
            }
        });

        // Observe task list changes to update the progress UI
        sharedViewModel.getTasksForDate().observe(getViewLifecycleOwner(), this::updateProgressUI);

        // Set initial date if not already set (e.g., on first launch)
        if (sharedViewModel.getSelectedDate().getValue() == null) {
            sharedViewModel.setDate(Calendar.getInstance().getTime()); // Set to today
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the UI when fragment becomes visible
        // Ensure tasks are loaded for the current selected date and user
        if (userId != -1 && sharedViewModel.getSelectedDate().getValue() != null) {
            sharedViewModel.loadTasksForDate(dbHelper, userId);
        } else if (userId != -1) {
            // If date isn't set, set it to today and then load tasks
            sharedViewModel.setDate(Calendar.getInstance().getTime());
        }
    }

    private void updateProgressUI(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            tvCompletedTasks.setText("0");
            tvPendingTasks.setText("0");
            tvTotalTasks.setText("0");
            tvProgressPercentage.setText("0%");
            progressBar.setProgress(0);
            return;
        }

        // Count completed and pending tasks for the selected date
        int totalTasks = tasks.size();
        int completedTasks = 0;
        for (Task task : tasks) {
            if (task.isCompleted()) {
                completedTasks++;
            }
        }
        int pendingTasks = totalTasks - completedTasks;
        int progress = (totalTasks > 0) ? (int) (((double) completedTasks / totalTasks) * 100) : 0;

        // Update the UI with tasks for selected date
        tvCompletedTasks.setText(String.valueOf(completedTasks));
        tvPendingTasks.setText(String.valueOf(pendingTasks));
        tvTotalTasks.setText(String.valueOf(totalTasks));
        tvProgressPercentage.setText(String.format(Locale.getDefault(), "%d%%", progress));
        progressBar.setProgress(progress);
    }
}