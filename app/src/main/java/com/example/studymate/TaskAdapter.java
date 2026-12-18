package com.example.studymate;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> taskList;
    private DatabaseHelper dbHelper;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onTaskDeleted();
        void onTaskStatusChanged();
        void onTaskEdited(Task task); // New method for editing
    }

    public TaskAdapter(Context context, List<Task> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.dbHelper = new DatabaseHelper(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvSubject.setText(task.getSubject());
        holder.tvDateTime.setText(String.format("%s at %s", task.getDate(), task.getTime()));
        holder.tvPriority.setText(task.getPriority());
        holder.cbCompleted.setChecked(task.isCompleted());

        // Apply strikethrough for completed tasks
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvSubject.setPaintFlags(holder.tvSubject.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvDateTime.setPaintFlags(holder.tvDateTime.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvSubject.setPaintFlags(holder.tvSubject.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvDateTime.setPaintFlags(holder.tvDateTime.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Handle checkbox changes
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            dbHelper.updateTaskStatus(task.getId(), isChecked);
            listener.onTaskStatusChanged(); // Notify fragment to refresh UI
        });

        // Handle delete icon click
        holder.ivDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Task")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteTask(task.getId());
                        Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show();
                        listener.onTaskDeleted(); // Notify fragment to refresh UI
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Handle edit icon click
        holder.ivEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskEdited(task); // Notify fragment to show edit dialog
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvDateTime, tvPriority;
        CheckBox cbCompleted;
        ImageView ivDelete, ivEdit; // Added ivEdit

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_task_title);
            tvSubject = itemView.findViewById(R.id.tv_task_subject);
            tvDateTime = itemView.findViewById(R.id.tv_task_datetime);
            tvPriority = itemView.findViewById(R.id.tv_task_priority);
            cbCompleted = itemView.findViewById(R.id.cb_task_completed);
            ivDelete = itemView.findViewById(R.id.iv_delete_task);
            ivEdit = itemView.findViewById(R.id.iv_edit_task); // Initialize edit icon
        }
    }
}