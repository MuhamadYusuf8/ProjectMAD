package com.presently.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.presently.adapters.AttendanceHistoryAdapter;
import com.presently.databinding.ActivityStudentHistoryBinding;
import com.presently.models.AttendanceRecord;
import java.util.ArrayList;
import java.util.List;

public class StudentHistoryActivity extends AppCompatActivity {

    private ActivityStudentHistoryBinding binding;
    private FirebaseFirestore db;
    private List<AttendanceRecord> records = new ArrayList<>();
    private AttendanceHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        adapter = new AttendanceHistoryAdapter(records);
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(adapter);

        loadHistory(uid);
    }

    private void loadHistory(String uid) {
        db.collection("attendance")
                .whereEqualTo("studentUid", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    records.clear();
                    for (var doc : snap.getDocuments()) {
                        AttendanceRecord r = doc.toObject(AttendanceRecord.class);
                        if (r != null) records.add(r);
                    }
                    adapter.notifyDataSetChanged();
                    binding.tvSummary.setText(records.size() + " session(s) attended");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
