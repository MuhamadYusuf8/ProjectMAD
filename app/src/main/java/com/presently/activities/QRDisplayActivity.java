package com.presently.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.presently.databinding.ActivityQrDisplayBinding;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class QRDisplayActivity extends AppCompatActivity {

    private ActivityQrDisplayBinding binding;
    private CountDownTimer countDownTimer;
    private ListenerRegistration attendeeListener;
    private FirebaseFirestore db;

    private String sessionId;
    private int durationSeconds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQrDisplayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        sessionId = getIntent().getStringExtra("sessionId");
        String courseName = getIntent().getStringExtra("courseName");
        String courseCode = getIntent().getStringExtra("courseCode");
        durationSeconds = getIntent().getIntExtra("durationSeconds", 300);

        binding.tvCourseName.setText(courseName);
        binding.tvCourseCode.setText(courseCode);

        generateQRCode(sessionId);
        startCountdown(durationSeconds * 1000L);
        listenForAttendees();
    }

    private void generateQRCode(String data) {
        try {
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(data, BarcodeFormat.QR_CODE, 600, 600);
            binding.ivQrCode.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startCountdown(long millisRemaining) {
        countDownTimer = new CountDownTimer(millisRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished);
                long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60;
                binding.tvCountdown.setText(
                        String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));

                // Change color to red when under 5 minutes
                if (minutes < 1) {
                    binding.tvCountdown.setTextColor(
                            getResources().getColor(com.presently.R.color.error, null));
                }
            }

            @Override
            public void onFinish() {
                binding.tvCountdown.setText("00:00");
                binding.tvSessionStatus.setText("ENDED");
                binding.tvSessionStatus.setBackgroundColor(
                        getResources().getColor(com.presently.R.color.error, null));
                binding.ivQrCode.setVisibility(View.INVISIBLE);

                // Mark session inactive in Firestore
                if (sessionId != null) {
                    db.collection("sessions").document(sessionId)
                            .update("active", false);
                }
            }
        }.start();
    }

    private void listenForAttendees() {
        if (sessionId == null) return;
        attendeeListener = db.collection("attendance")
                .whereEqualTo("sessionId", sessionId)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots != null) {
                        int count = snapshots.size();
                        binding.tvStudentCount.setText(count + " student"
                                + (count == 1 ? "" : "s") + " marked present");
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (attendeeListener != null) attendeeListener.remove();
    }
}
