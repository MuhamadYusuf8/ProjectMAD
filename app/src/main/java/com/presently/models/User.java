package com.presently.models;

public class User {
    private String uid;
    private String fullName;
    private String email;
    private String studentId;
    private String role; // "lecturer" or "student"

    public User() {}

    public User(String uid, String fullName, String email, String studentId, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.studentId = studentId;
        this.role = role;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isLecturer() { return "lecturer".equals(role); }
}
