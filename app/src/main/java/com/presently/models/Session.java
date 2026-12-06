package com.presently.models;

public class Session {
    private String sessionId;
    private String courseName;
    private String courseCode;
    private String lecturerId;
    private String lecturerName;
    private long startTime;      // epoch millis
    private long endTime;        // epoch millis
    private int durationSeconds; // matches Firestore field name
    private boolean active;
    private int attendeeCount;

    public Session() {}

    public Session(String sessionId, String courseName, String courseCode,
                   String lecturerId, String lecturerName,
                   long startTime, int durationSeconds) {
        this.sessionId = sessionId;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.lecturerId = lecturerId;
        this.lecturerName = lecturerName;
        this.startTime = startTime;
        this.durationSeconds = durationSeconds;
        this.endTime = startTime + (durationSeconds * 1000L);
        this.active = true;
        this.attendeeCount = 0;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > endTime;
    }

    /** Convenience method used in PdfExporter and UI */
    public int getDurationMinutes() {
        return durationSeconds / 60;
    }

    // Getters and setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getLecturerId() { return lecturerId; }
    public void setLecturerId(String lecturerId) { this.lecturerId = lecturerId; }

    public String getLecturerName() { return lecturerName; }
    public void setLecturerName(String lecturerName) { this.lecturerName = lecturerName; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getAttendeeCount() { return attendeeCount; }
    public void setAttendeeCount(int attendeeCount) { this.attendeeCount = attendeeCount; }
}
