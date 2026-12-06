package com.presently.models;

public class AttendanceRecord {
    private String recordId;
    private String sessionId;
    private String studentId;
    private String studentUid;
    private String studentName;
    private String courseName;
    private String courseCode;
    private long timestamp;
    private String status; // "present"

    public AttendanceRecord() {}

    public AttendanceRecord(String sessionId, String studentId, String studentUid,
                            String studentName, String courseName, String courseCode) {
        this.sessionId = sessionId;
        this.studentId = studentId;
        this.studentUid = studentUid;
        this.studentName = studentName;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.timestamp = System.currentTimeMillis();
        this.status = "present";
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentUid() { return studentUid; }
    public void setStudentUid(String studentUid) { this.studentUid = studentUid; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
