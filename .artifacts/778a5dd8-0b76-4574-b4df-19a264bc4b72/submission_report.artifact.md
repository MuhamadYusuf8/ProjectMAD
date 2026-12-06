# Comprehensive Project Report: Presently – Smart QR Attendance System

**Subject:** Mobile Application Development (Semester 20261)
**Study Program:** Informatics / Information Systems
**Project Repository:** [GitHub Repository Link](https://github.com/your-username/presently)
**Team Members:** [Student Name 1], [Student Name 2], [Student Name 3]

---

## 1. Introduction & Project Background
Paper-based attendance sheets in university lectures are inefficient, susceptible to proxy signing, and difficult to compile into reports. **Presently** is a native Android application developed in Java that solves this real-world problem by providing a secure, real-time, QR code-based attendance tracking system backed by Firebase Cloud Firestore and Authentication.

---

## 2. Fulfillment of Project Requirements (`Project (1).pdf`)

| Requirement | Implementation Details in Presently | Status |
| :--- | :--- | :---: |
| **Intent & Activity** | Implemented 10 distinct Activities communicating seamlessly via Android `Intent` with extras. | ✅ Yes |
| **Text Input** | Used extensively across login, registration, and session creation (`TextInputEditText`). | ✅ Yes |
| **Password Input** | Implemented with secure input type and visibility toggle (`tilPassword`). | ✅ Yes |
| **Selection (Spinner)** | Used in `CreateSessionActivity` for selecting session duration (`spinnerDuration`). | ✅ Yes |
| **Checkbox** | Included in `RegisterActivity` (`cbTerms`) for agreeing to university regulations. | ✅ Yes |
| **Button** | Styled Material Design buttons (`MaterialButton`) for all user actions. | ✅ Yes |
| **SeekBar** | Used in `CreateSessionActivity` (`seekBarGrace`) for configuring late attendance grace periods (0–30 mins). | ✅ Yes |
| **Database** | Integrated **Firebase Authentication** and **Firebase Firestore** (NoSQL cloud database). | ✅ Yes |
| **Workflow & Aesthetics** | Modern Material 3 design, role-based dashboards (Lecturer & Student), real-time listeners, and PDF report generation. | ✅ Yes |

---

## 3. Page-by-Page Application Walkthrough & Screenshots

### Page 1: Splash Screen (`SplashActivity.java`)
- **Description:** The entry point of the application. It displays the app logo and branding with a smooth animation/delay.
- **Workflow:** Automatically checks if a user is already logged in (`FirebaseAuth`). If authenticated, it routes the user to either the `LecturerDashboardActivity` or `StudentDashboardActivity` based on their role stored in Firestore. Otherwise, it navigates to `LoginActivity`.
- **UI Components:** `ImageView`, `TextView`, `ProgressBar`.

> ![Splash Screen Screenshot](screenshots/splash_screen.png)
> *Figure 1.1: Splash Screen loading interface*

---

### Page 2: Login Screen (`LoginActivity.java`)
- **Description:** Allows existing users (Lecturers and Students) to log into their accounts using their university email and password.
- **Workflow:** Validates input fields, authenticates via Firebase Auth, queries the `users` collection to retrieve the user role, and routes to the appropriate dashboard.
- **UI Components:** Text Inputs (`TextInputEditText`), Password input with toggle, `MaterialButton` (Login), and navigation link to Register.

> ![Login Screen Screenshot](screenshots/login_screen.png)
> *Figure 2.1: Login Form with Email and Password inputs*

---

### Page 3: Registration Screen (`RegisterActivity.java`)
- **Description:** Form for creating new accounts. Automatically detects whether the user is a Lecturer (`@umu.ac.ug`) or a Student (`@stud.umu.ac.ug`) based on email domain.
- **Workflow:** Validates all fields, creates the Firebase Auth user, and writes the user profile (`uid`, `fullName`, `email`, `studentId`, `role`) to the `users` Firestore collection.
- **UI Components:**
  - **Text Input**: Full Name, University Email, Student ID.
  - **Password Input**: Secure password with toggle.
  - **Checkbox (`cbTerms`)**: Mandatory agreement to university attendance regulations.
  - **Button**: Register button.

> ![Register Screen Screenshot](screenshots/register_screen.png)
> *Figure 3.1: Registration form featuring Text Input, Password input, and Terms Checkbox*

---

### Page 4: Lecturer Dashboard (`LecturerDashboardActivity.java`)
- **Description:** The central hub for lecturers upon logging in.
- **Workflow:** Displays welcome banner, lists all attendance sessions created by the lecturer in real time, and provides buttons to create a new session or view attendance reports.
- **UI Components:** `RecyclerView` for listing sessions (`item_session.xml`), `FloatingActionButton` / `MaterialButton` to create a session, and toolbar menu.

> ![Lecturer Dashboard Screenshot](screenshots/lecturer_dashboard.png)
> *Figure 4.1: Lecturer Dashboard showing active sessions*

---

### Page 5: Create Session Form (`CreateSessionActivity.java`)
- **Description:** Form where lecturers configure and launch a new attendance session.
- **Workflow:** Lecturer enters course name and code, selects session duration via **Spinner**, sets late attendance tolerance via **SeekBar**, and generates a secure QR code.
- **UI Components:**
  - **Text Input**: Course Name, Course Code.
  - **Spinner (`spinnerDuration`)**: Dropdown selection for session active time (30s to 300s).
  - **SeekBar (`seekBarGrace`)**: Interactive slider (0 to 30 minutes) with live text updates (`tvSeekBarLabel`).
  - **Button**: Generate QR Code button.

> ![Create Session Screenshot](screenshots/create_session.png)
> *Figure 5.1: Create Session form featuring Spinner, SeekBar, and Text Inputs*

---

### Page 6: QR Display Screen (`QRDisplayActivity.java`)
- **Description:** Displays the generated QR code representing the session and tracks attendance in real time.
- **Workflow:** Encodes session details into a QR code using ZXing (`ZXing QR library`). Establishes a real-time Firestore snapshot listener on the `attendance` collection to update the live student attendee counter as students check in.
- **UI Components:** `ImageView` (QR Code), `TextView` (Live attendee counter), and finish button.

> ![QR Display Screenshot](screenshots/qr_display.png)
> *Figure 6.1: Live QR Code display with real-time attendee count*

---

### Page 7: Attendance Report & PDF Export (`AttendanceReportActivity.java`, `PdfExporter.java`)
- **Description:** Summary report view for lecturers to review attendance records and export them to PDF.
- **Workflow:** Queries Firestore for attendance logs matching the session, populates a RecyclerView adapter, and utilizes `iText PDF` library to generate and save a formatted PDF report on device storage.
- **UI Components:** `RecyclerView` (`item_attendance_history.xml`), `MaterialButton` (Download PDF).

> ![Attendance Report Screenshot](screenshots/attendance_report.png)
> *Figure 7.1: Attendance Report and PDF Export interface*

---

### Page 8: Student Dashboard (`StudentDashboardActivity.java`)
- **Description:** The central hub for students upon logging in.
- **Workflow:** Greets the student and provides quick options to scan a lecturer's session QR code or view personal attendance history.
- **UI Components:** Welcome card, `MaterialButton` (Scan QR), `MaterialButton` (View History).

> ![Student Dashboard Screenshot](screenshots/student_dashboard.png)
> *Figure 8.1: Student Dashboard menu*

---

### Page 9: Scan QR Screen (`ScanQRActivity.java`)
- **Description:** Barcode and QR code scanner interface using the device camera.
- **Workflow:** Integrates `JourneyApps ZXing Android Embedded` scanner. When a student scans a lecturer's session QR code, the app validates session activity in Firestore and records the student's attendance in the `attendance` collection.
- **UI Components:** Camera preview surface, barcode scanner overlay, and result handlers.

> ![Scan QR Screenshot](screenshots/scan_qr.png)
> *Figure 9.1: Camera QR Code scanning screen*

---

### Page 10: Student Attendance History (`StudentHistoryActivity.java`)
- **Description:** Personal attendance log for students.
- **Workflow:** Queries the `attendance` collection filtered by the student's UID, ordered by timestamp in descending order, and displays total attendance count.
- **UI Components:** `RecyclerView` (`item_attendance_history.xml`), `TextView` (Summary counter).

> ![Student History Screenshot](screenshots/student_history.png)
> *Figure 10.1: Student attendance history log*

---

## 4. Technical Architecture & Database Design

### Firebase Firestore Collections Schema
1. **`users` Collection**:
   - `uid` (String): Firebase Auth unique identifier.
   - `fullName` (String): User's full name.
   - `email` (String): University email (`@umu.ac.ug` or `@stud.umu.ac.ug`).
   - `studentId` (String): Student registration ID (if student).
   - `role` (String): `"lecturer"` or `"student"`.

2. **`sessions` Collection**:
   - `sessionId` (String): Unique UUID for the session.
   - `courseName` (String): Name of the lecture course.
   - `courseCode` (String): Course code (e.g., `CS301`).
   - `lecturerId` (String): UID of the creating lecturer.
   - `startTime` (Timestamp): Session creation time.
   - `gracePeriodMinutes` (Integer): Value from the **SeekBar**.
   - `active` (Boolean): Session status.

3. **`attendance` Collection**:
   - `studentUid` (String): UID of checking-in student.
   - `studentName` (String): Name of student.
   - `sessionId` (String): Associated session ID.
   - `timestamp` (Timestamp): Exact check-in time.

---

## 5. Conclusion
The **Presently** application is a fully functional, end-to-end Android application built with modern Java, Material 3 design, and Firebase cloud infrastructure. It successfully satisfies all academic and technical requirements outlined in **`Project (1).pdf`**, incorporating Activities, Intents, comprehensive form controls (Text Input, Password, Spinner, Checkbox, Button, SeekBar), and cloud database synchronization.
