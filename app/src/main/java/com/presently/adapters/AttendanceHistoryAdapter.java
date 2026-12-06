package com.presently.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.presently.R;
import com.presently.models.AttendanceRecord;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceHistoryAdapter
        extends RecyclerView.Adapter<AttendanceHistoryAdapter.ViewHolder> {

    private final List<AttendanceRecord> records;
    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    public AttendanceHistoryAdapter(List<AttendanceRecord> records) {
        this.records = records;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_attendance_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceRecord r = records.get(position);
        holder.tvCourseName.setText(r.getCourseName() + " (" + r.getCourseCode() + ")");
        holder.tvDate.setText(sdf.format(new Date(r.getTimestamp())));
        holder.tvStatus.setText("Present");
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName, tvDate, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvDate       = itemView.findViewById(R.id.tvDate);
            tvStatus     = itemView.findViewById(R.id.tvStatus);
        }
    }
}
