package com.example.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TasksFragment extends Fragment {

    private ImageView ivProfile;
    private ImageView ivFilter;
    private TextView tvTotalCount;
    private TextView tvPendingCount;
    private TextView tvCompletedCount;
    private RecyclerView rvTasks;

    private DatabaseHelper dbHelper;
    private int userId;
    private String userEmail;
    private TaskAdapter taskAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_task, container, false);

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(getContext());

        // Get userId and userEmail from arguments or activity
        if (getActivity() != null) {
            userId = getActivity().getIntent().getIntExtra("USER_ID", -1);
            userEmail = getActivity().getIntent().getStringExtra("USER_EMAIL");
        }

        // Find views
        ivProfile = view.findViewById(R.id.iv_profile);
        ivFilter = view.findViewById(R.id.iv_filter);
        tvTotalCount = view.findViewById(R.id.tv_total_count);
        tvPendingCount = view.findViewById(R.id.tv_pending_count);
        tvCompletedCount = view.findViewById(R.id.tv_completed_count);
        rvTasks = view.findViewById(R.id.rv_tasks);

        // Setup RecyclerView
        rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));

        // Load tasks and statistics
        loadTasks();
        updateStatistics();

        // Profile button click - Navigate to ProfileActivity
        ivProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ProfileActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            }
        });

        // Filter button click (optional - add your filter logic)
        ivFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Add filter functionality here if needed
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning to this fragment
        loadTasks();
        updateStatistics();
    }

    private void loadTasks() {
        if (userId == -1) {
            return;
        }

        // Get all tasks for the user
        List<Task> taskList = dbHelper.getAllTasks(userId);

        // Setup adapter with your existing TaskAdapter
        taskAdapter = new TaskAdapter(getContext(), taskList, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onTaskDeleted() {
                // Refresh statistics when task is deleted
                updateStatistics();
            }

            @Override
            public void onTaskStatusChanged() {
                // Refresh statistics when task status changes
                updateStatistics();
            }

            @Override
            public void onTaskEdited(Task task) {
                // Refresh data when task is edited
                loadTasks();
                updateStatistics();
            }
        });

        rvTasks.setAdapter(taskAdapter);
    }

    private void updateStatistics() {
        if (userId == -1) {
            return;
        }

        // Get counts from database
        int totalTasks = dbHelper.getTasksCount(userId, "total");
        int completedTasks = dbHelper.getTasksCount(userId, "completed");
        int pendingTasks = dbHelper.getTasksCount(userId, "pending");

        // Update TextViews
        tvTotalCount.setText(String.valueOf(totalTasks));
        tvCompletedCount.setText(String.valueOf(completedTasks));
        tvPendingCount.setText(String.valueOf(pendingTasks));
    }
}
