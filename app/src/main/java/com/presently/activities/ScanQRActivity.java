package com.presently.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;
import androidx.activity.result.ActivityResultLauncher;
import com.presently.R;
import java.util.HashMap;
import java.util.Map;

public class ScanQRActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), this::handleScanResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // No layout needed — ZXing opens its own scanner UI
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        launchScanner();
    }

    private void launchScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Point camera at the session QR code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        options.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
        barcodeLauncher.launch(options);
    }

    private void handleScanResult(ScanIntentResult result) {
        if (result.getContents() == null) {
            // User cancelled
            finish();
            return;
        }

        String sessionId = result.getContents();
        markAttendance(sessionId);
    }

    private void markAttendance(String sessionId) {
        String uid = auth.getCurrentUser().getUid();

        // 1. Verify session is still active
        db.collection("sessions").document(sessionId).get()
                .addOnSuccessListener(sessionDoc -> {
                    if (!sessionDoc.exists()) {
                        toast("Invalid QR code.");
                        finish();
                        return;
                    }

                    Boolean active = sessionDoc.getBoolean("active");
                    Long endTime = sessionDoc.getLong("endTime");
                    if (active == null || !active
                            || (endTime != null && System.currentTimeMillis() > endTime)) {
                        toast("This session has expired.");
                        finish();
                        return;
                    }

                    String courseName = sessionDoc.getString("courseName");
                    String courseCode = sessionDoc.getString("courseCode");

                    // 2. Check if already marked
                    db.collection("attendance")
                            .whereEqualTo("sessionId", sessionId)
                            .whereEqualTo("studentUid", uid)
                            .get()
                            .addOnSuccessListener(existing -> {
                                if (!existing.isEmpty()) {
                                    toast("Attendance already recorded for this session.");
                                    finish();
                                    return;
                                }

                                // 3. Get student profile and write record
                                db.collection("users").document(uid).get()
                                        .addOnSuccessListener(userDoc -> {
                                            String studentName = userDoc.getString("fullName");
                                            String studentId  = userDoc.getString("studentId");

                                            Map<String, Object> record = new HashMap<>();
                                            record.put("sessionId", sessionId);
                                            record.put("studentUid", uid);
                                            record.put("studentId", studentId != null ? studentId : "");
                                            record.put("studentName", studentName != null ? studentName : "");
                                            record.put("courseName", courseName);
                                            record.put("courseCode", courseCode);
                                            record.put("timestamp", System.currentTimeMillis());
                                            record.put("status", "present");

                                            db.collection("attendance").add(record)
                                                    .addOnSuccessListener(ref -> {
                                                        // Increment attendee count
                                                        db.collection("sessions")
                                                                .document(sessionId)
                                                                .update("attendeeCount",
                                                                        com.google.firebase.firestore.FieldValue.increment(1));
                                                        toast("✓ Attendance marked successfully!");
                                                        finish();
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        toast("Error saving attendance: " + e.getMessage());
                                                        finish();
                                                    });
                                        });
                            });
                })
                .addOnFailureListener(e -> {
                    toast("Connection error: " + e.getMessage());
                    finish();
                });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
