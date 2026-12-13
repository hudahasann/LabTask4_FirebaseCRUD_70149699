package com.uol.uolinternshiptracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ApplicationViewHolder> {

    public interface OnApplicationActionListener {
        void onApplicationClick(InternshipApplication app);
        void onApplicationLongClick(InternshipApplication app);
    }

    private final List<InternshipApplication> applications;
    private final OnApplicationActionListener listener;

    public ApplicationAdapter(List<InternshipApplication> applications, OnApplicationActionListener listener) {
        this.applications = applications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ApplicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ApplicationViewHolder(view, applications, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplicationViewHolder holder, int position) {
        InternshipApplication app = applications.get(position);
        holder.tvCompany.setText(app.getCompany());
        holder.tvRole.setText(app.getRole());
        holder.tvAppliedOn.setText("Applied " + app.getAppliedOn());

        String status = app.getStatus() != null ? app.getStatus().toUpperCase(Locale.US) : "APPLIED";
        holder.tvStatus.setText(status);

        switch (status) {
            case "INTERVIEW":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEF3C7"));
                holder.tvStatus.setTextColor(Color.parseColor("#B45309"));
                break;
            case "OFFER":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#DCFCE7"));
                holder.tvStatus.setTextColor(Color.parseColor("#15803D"));
                break;
            case "REJECTED":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEE2E2"));
                holder.tvStatus.setTextColor(Color.parseColor("#B91C1C"));
                break;
            default:
                holder.tvStatus.setBackgroundColor(Color.parseColor("#DBEAFE"));
                holder.tvStatus.setTextColor(Color.parseColor("#1D4ED8"));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ApplicationViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCompany, tvRole, tvStatus, tvAppliedOn;

        ApplicationViewHolder(@NonNull View itemView,
                              List<InternshipApplication> list,
                              OnApplicationActionListener listener) {
            super(itemView);
            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvAppliedOn = itemView.findViewById(R.id.tvAppliedOn);

            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onApplicationClick(list.get(pos));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onApplicationLongClick(list.get(pos));
                    return true;
                }
                return false;
            });
        }
    }
}
