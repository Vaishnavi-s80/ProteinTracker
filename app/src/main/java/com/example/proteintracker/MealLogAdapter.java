package com.example.proteintracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MealLogAdapter extends RecyclerView.Adapter<MealLogAdapter.ViewHolder> {

    public interface OnDeleteClickListener {
        void onDelete(MealLog log, int position);
    }

    private List<MealLog> logs;
    private OnDeleteClickListener deleteListener;

    public MealLogAdapter(List<MealLog> logs, OnDeleteClickListener deleteListener) {
        this.logs           = logs;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MealLog log = logs.get(position);
        holder.tvFoodName.setText(log.getFoodName());
        holder.tvProtein.setText(log.getProtein() + "g protein");
        holder.tvTime.setText(log.getTime());
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_ID) {
                deleteListener.onDelete(log, pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return logs == null ? 0 : logs.size();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < logs.size()) {
            logs.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, logs.size());
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvProtein, tvTime;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvLogFoodName);
            tvProtein  = itemView.findViewById(R.id.tvLogProtein);
            tvTime     = itemView.findViewById(R.id.tvLogTime);
            btnDelete  = itemView.findViewById(R.id.btnDeleteLog);
        }
    }
}