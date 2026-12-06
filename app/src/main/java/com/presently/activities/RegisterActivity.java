package com.presently.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.presently.databinding.ActivityRegisterBinding;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private static final String LECTURER_DOMAIN = "@umu.ac.ug";
    private static final String STUDENT_DOMAIN  = "@stud.umu.ac.ug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();
        db   = FirebaseFirestore.getInstance();

        // Hide the lecturer toggle — role is determined by email domain
        binding.switchLecturer.setVisibility(View.GONE);

        // Live hint: show detected role as user types email
        binding.etEmail.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                String email = s.toString().trim().toLowerCase();
                if (email.endsWith(STUDENT_DOMAIN)) {
                    binding.tilEmail.setHelperText("Student account detected");
                    binding.tilStudentId.setVisibility(View.VISIBLE);
                } else if (email.endsWith(LECTURER_DOMAIN)) {
                    binding.tilEmail.setHelperText("Lecturer account detected");
                    binding.tilStudentId.setVisibility(View.GONE);
                } else if (email.contains("@")) {
                    binding.tilEmail.setHelperText(
                            "Use @stud.umu.ac.ug (student) or @umu.ac.ug (lecturer)");
                } else {
                    binding.tilEmail.setHelperText(null);
                }
            }
        });

        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        String fullName = binding.etFullName.getText() != null
                ? binding.etFullName.getText().toString().trim() : "";
        String studentId = binding.etStudentId.getText() != null
                ? binding.etStudentId.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim().toLowerCase() : "";
        String password = binding.etPassword.getText() != null
                ? binding.etPassword.getText().toString().trim() : "";

        // Validate fields
        if (fullName.isEmpty()) {
            binding.tilFullName.setError("Full name is required");
            return;
        }
        if (email.isEmpty()) {
            binding.tilEmail.setError("Email is required");
            return;
        }
        if (password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!binding.cbTerms.isChecked()) {
            Toast.makeText(this, "Please agree to university attendance policy regulations", Toast.LENGTH_SHORT).show();
            return;
        }

        // Determine role from email domain
        String role;
        if (email.endsWith(STUDENT_DOMAIN)) {
            role = "student";
            if (studentId.isEmpty()) {
                binding.tilStudentId.setError("Student ID is required");
                return;
            }
        } else if (email.endsWith(LECTURER_DOMAIN)) {
            role = "lecturer";
        } else {
            // Reject any other email domain
            binding.tilEmail.setError(
                    "Only @umu.ac.ug or @stud.umu.ac.ug emails are allowed");
            return;
        }

        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilStudentId.setError(null);

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnRegister.setEnabled(false);

        String finalRole = role;
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();

                    Map<String, Object> userData = new HashMap<>();
                    userData.put("uid", uid);
                    userData.put("fullName", fullName);
                    userData.put("email", email);
                    userData.put("studentId", studentId);
                    userData.put("role", finalRole);

                    db.collection("users").document(uid)
                            .set(userData)
                            .addOnSuccessListener(unused -> {
                                binding.progressBar.setVisibility(View.GONE);
                                String msg = finalRole.equals("lecturer")
                                        ? "Lecturer account created!"
                                        : "Student account created!";
                                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                                if (finalRole.equals("lecturer")) {
                                    startActivity(new Intent(this,
                                            LecturerDashboardActivity.class));
                                } else {
                                    startActivity(new Intent(this,
                                            StudentDashboardActivity.class));
                                }
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                binding.progressBar.setVisibility(View.GONE);
                                binding.btnRegister.setEnabled(true);
                                Toast.makeText(this,
                                        "Failed to save profile: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnRegister.setEnabled(true);
                    Toast.makeText(this,
                            "Registration failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
