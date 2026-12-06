package com.presently.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.presently.databinding.ActivityCreateSessionBinding;
import com.presently.models.Session;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CreateSessionActivity extends AppCompatActivity {

    private ActivityCreateSessionBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final List<String> durations = Arrays.asList(
            "30 seconds", "60 seconds", "120 seconds",
            "180 seconds", "300 seconds");
    private final int[] durationValues = {30, 60, 120, 180, 300};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateSessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, durations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDuration.setAdapter(adapter);
        binding.spinnerDuration.setSelection(2);

        binding.seekBarGrace.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                binding.tvSeekBarLabel.setText("Late Grace Period: " + progress + " minutes");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        binding.btnGenerateQR.setOnClickListener(v -> createSession());
    }

    private void createSession() {
        String courseName = binding.etCourseName.getText() != null
                ? binding.etCourseName.getText().toString().trim() : "";
        String courseCode = binding.etCourseCode.getText() != null
                ? binding.etCourseCode.getText().toString().trim() : "";

        if (courseName.isEmpty()) { binding.tilCourseName.setError("Course name required"); return; }
        if (courseCode.isEmpty()) { binding.tilCourseCode.setError("Course code required"); return; }
        binding.tilCourseName.setError(null);
        binding.tilCourseCode.setError(null);

        int selectedIndex = binding.spinnerDuration.getSelectedItemPosition();
        int duration = durationValues[selectedIndex];

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnGenerateQR.setEnabled(false);

        String uid = auth.getCurrentUser().getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    String lecturerName = doc.getString("fullName");
                    String sessionId = UUID.randomUUID().toString();
                    long now = System.currentTimeMillis();

                    Map<String, Object> sessionData = new HashMap<>();
                    sessionData.put("sessionId", sessionId);
                    sessionData.put("courseName", courseName);
                    sessionData.put("courseCode", courseCode.toUpperCase());
                    sessionData.put("lecturerId", uid);
                    sessionData.put("lecturerName", lecturerName != null ? lecturerName : "");
                    sessionData.put("startTime", now);
                    sessionData.put("durationSeconds", duration);
                    sessionData.put("endTime", now + (duration * 1000L));
                    sessionData.put("gracePeriodMinutes", binding.seekBarGrace.getProgress());
                    sessionData.put("active", true);
                    sessionData.put("attendeeCount", 0);

                    db.collection("sessions").document(sessionId)
                            .set(sessionData)
                            .addOnSuccessListener(unused -> {
                                binding.progressBar.setVisibility(View.GONE);
                                Intent intent = new Intent(this, QRDisplayActivity.class);
                                intent.putExtra("sessionId", sessionId);
                                intent.putExtra("courseName", courseName);
                                intent.putExtra("courseCode", courseCode.toUpperCase());
                                intent.putExtra("durationSeconds", duration);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                binding.progressBar.setVisibility(View.GONE);
                                binding.btnGenerateQR.setEnabled(true);
                                Toast.makeText(this, "Error: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                });
    }
}
