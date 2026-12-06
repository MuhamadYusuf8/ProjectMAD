package com.presently.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.presently.adapters.SessionAdapter;
import com.presently.databinding.ActivityAttendanceReportBinding;
import com.presently.models.Session;
import com.presently.utils.PdfExporter;
import java.util.ArrayList;
import java.util.List;

public class AttendanceReportActivity extends AppCompatActivity {

    private ActivityAttendanceReportBinding binding;
    private FirebaseFirestore db;
    private List<Session> sessions = new ArrayList<>();
    private SessionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAttendanceReportBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        adapter = new SessionAdapter(sessions);
        binding.rvSessions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSessions.setAdapter(adapter);

        loadSessions(uid);

        binding.btnDownloadPdf.setOnClickListener(v -> exportPdf());
    }

    private void loadSessions(String lecturerId) {
        binding.progressBar.setVisibility(View.VISIBLE);
        db.collection("sessions")
                .whereEqualTo("lecturerId", lecturerId)
                .orderBy("startTime", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    binding.progressBar.setVisibility(View.GONE);
                    sessions.clear();
                    for (var doc : snap.getDocuments()) {
                        Session s = doc.toObject(Session.class);
                        if (s != null) sessions.add(s);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void exportPdf() {
        if (sessions.isEmpty()) {
            Toast.makeText(this, "No sessions to export.", Toast.LENGTH_SHORT).show();
            return;
        }
        PdfExporter.exportSessionReport(this, sessions, db);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
