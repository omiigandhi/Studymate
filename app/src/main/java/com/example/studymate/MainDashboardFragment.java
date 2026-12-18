package com.example.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainDashboardFragment extends Fragment {

    private MaterialCardView cardTasks, cardPlanner, cardProgress, cardProfile, cardStudyMode;
    private TextView tvTodayDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main_dashboard, container, false);

        // Initialize views
        cardTasks = view.findViewById(R.id.card_tasks);
        cardPlanner = view.findViewById(R.id.card_planner);
        cardProgress = view.findViewById(R.id.card_progress);
        cardProfile = view.findViewById(R.id.card_profile);
        cardStudyMode = view.findViewById(R.id.card_study_mode);
        tvTodayDate = view.findViewById(R.id.tv_today_date);

        // Set today's date
        setTodayDate();

        // Set click listeners
        cardTasks.setOnClickListener(v -> navigateToFragment(new TasksFragment()));

        cardPlanner.setOnClickListener(v -> navigateToFragment(new PlannerFragment()));

        cardProgress.setOnClickListener(v -> navigateToFragment(new ProgressFragment()));

        cardProfile.setOnClickListener(v -> {
            // Navigate to ProfileActivity
            Intent intent = new Intent(getActivity(), ProfileActivity.class);
            startActivity(intent);
        });

        cardStudyMode.setOnClickListener(v -> {
            // Handle Study Mode navigation
            Toast.makeText(getContext(), "Study Mode - Coming Soon!", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    private void setTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        tvTodayDate.setText(currentDate);
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }
}