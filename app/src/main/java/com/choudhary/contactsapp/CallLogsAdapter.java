package com.choudhary.contactsapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CallLogsAdapter extends RecyclerView.Adapter<CallLogsAdapter.CallLogViewHolder> {
    private ArrayList<ModelCall> callLogs;

    public CallLogsAdapter(ArrayList<ModelCall> callLogs) {
        this.callLogs = callLogs;
    }

    @NonNull
    @Override
    public CallLogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.call_log_item, parent, false);
        return new CallLogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CallLogViewHolder holder, int position) {
        ModelCall call = callLogs.get(position);
        holder.nameTextView.setText(call.getName());
        holder.numberTextView.setText(call.getNumber());
        holder.typeTextView.setText(call.getCalltype());
        holder.dateTextView.setText(call.getDate());
        
        // Set icon color based on call type
        int iconColor = android.R.color.darker_gray;
        String callType = call.getCalltype();
        if (callType.equals("INCOMING")) {
            iconColor = android.R.color.holo_green_dark;
        } else if (callType.equals("OUTGOING")) {
            iconColor = android.R.color.holo_blue_dark;
        } else if (callType.equals("MISSED") || callType.equals("REJECTED")) {
            iconColor = android.R.color.holo_red_dark;
        }
        holder.callTypeIcon.setColorFilter(holder.itemView.getContext().getResources().getColor(iconColor));
    }

    @Override
    public int getItemCount() {
        return callLogs.size();
    }

    static class CallLogViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, numberTextView, typeTextView, dateTextView;
        ImageView callTypeIcon;

        public CallLogViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            numberTextView = itemView.findViewById(R.id.numberTextView);
            typeTextView = itemView.findViewById(R.id.typeTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            callTypeIcon = itemView.findViewById(R.id.callTypeIcon);
        }
    }
} 