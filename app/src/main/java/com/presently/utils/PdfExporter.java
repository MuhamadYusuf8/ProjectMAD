package com.presently.utils;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.OutputStream;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.presently.models.Session;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class PdfExporter {

    public static void exportSessionReport(Context context, List<Session> sessions,
                                           FirebaseFirestore db) {
        new Thread(() -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                SimpleDateFormat fileSdf =
                        new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
                String fileName = "Presently_Report_" + fileSdf.format(new Date()) + ".pdf";

                // Write to public Downloads folder (visible in Files app)
                Uri pdfUri;
                OutputStream outputStream;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Android 10+ — use MediaStore (no permissions needed)
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                    values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                    values.put(MediaStore.Downloads.RELATIVE_PATH,
                            Environment.DIRECTORY_DOWNLOADS + "/Presently");
                    pdfUri = context.getContentResolver()
                            .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    outputStream = context.getContentResolver().openOutputStream(pdfUri);
                } else {
                    // Android 9 and below — write directly to Downloads
                    File dir = new File(
                            Environment.getExternalStoragePublicDirectory(
                                    Environment.DIRECTORY_DOWNLOADS), "Presently");
                    if (!dir.exists()) dir.mkdirs();
                    File pdfFile = new File(dir, fileName);
                    pdfUri = Uri.fromFile(pdfFile);
                    outputStream = new FileOutputStream(pdfFile);
                }

                Document document = new Document(PageSize.A4, 40, 40, 60, 40);
                PdfWriter.getInstance(document, outputStream);
                document.open();

                // Title
                Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20,
                        new BaseColor(21, 101, 192));
                Paragraph title = new Paragraph("Presently – Attendance Report", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                title.setSpacingAfter(6f);
                document.add(title);

                Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 11,
                        new BaseColor(117, 117, 117));
                Paragraph generated = new Paragraph(
                        "Generated: " + sdf.format(new Date()), subFont);
                generated.setAlignment(Element.ALIGN_CENTER);
                generated.setSpacingAfter(20f);
                document.add(generated);

                Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13,
                        BaseColor.BLACK);
                Font bodyFont   = FontFactory.getFont(FontFactory.HELVETICA, 11,
                        BaseColor.BLACK);
                Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11,
                        BaseColor.WHITE);

                for (Session session : sessions) {
                    // Session header block
                    Paragraph sectionTitle = new Paragraph(
                            session.getCourseName() + " (" + session.getCourseCode() + ")",
                            sectionFont);
                    sectionTitle.setSpacingBefore(14f);
                    sectionTitle.setSpacingAfter(4f);
                    document.add(sectionTitle);

                    document.add(new Paragraph(
                            "Date: " + sdf.format(new Date(session.getStartTime())), bodyFont));
                    document.add(new Paragraph(
                            "Duration: " + session.getDurationMinutes() + " minutes", bodyFont));
                    document.add(new Paragraph(
                            "Total Present: " + session.getAttendeeCount(), bodyFont));

                    // Attendance table
                    PdfPTable table = new PdfPTable(3);
                    table.setWidthPercentage(100);
                    table.setSpacingBefore(8f);
                    table.setSpacingAfter(12f);
                    table.setWidths(new float[]{2f, 3f, 2f});

                    // Header row
                    BaseColor headerBg = new BaseColor(21, 101, 192);
                    for (String h : new String[]{"Student ID", "Full Name", "Time"}) {
                        PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                        cell.setBackgroundColor(headerBg);
                        cell.setPadding(6f);
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        table.addCell(cell);
                    }

                    // Fetch attendance records synchronously via latch
                    java.util.concurrent.CountDownLatch latch =
                            new java.util.concurrent.CountDownLatch(1);
                    SimpleDateFormat timeSdf =
                            new SimpleDateFormat("hh:mm a", Locale.getDefault());
                    AtomicInteger rowCount = new AtomicInteger(0);

                    db.collection("attendance")
                            .whereEqualTo("sessionId", session.getSessionId())
                            .orderBy("timestamp")
                            .get()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful() && task.getResult() != null) {
                                    boolean alt = false;
                                    for (var doc : task.getResult().getDocuments()) {
                                        String sid  = doc.getString("studentId");
                                        String name = doc.getString("studentName");
                                        Long ts     = doc.getLong("timestamp");

                                        BaseColor rowBg = alt
                                                ? new BaseColor(227, 242, 253)
                                                : BaseColor.WHITE;
                                        for (String val : new String[]{
                                                sid  != null ? sid  : "-",
                                                name != null ? name : "-",
                                                ts   != null ? timeSdf.format(new Date(ts)) : "-"
                                        }) {
                                            PdfPCell cell = new PdfPCell(
                                                    new Phrase(val, bodyFont));
                                            cell.setBackgroundColor(rowBg);
                                            cell.setPadding(5f);
                                            table.addCell(cell);
                                        }
                                        alt = !alt;
                                        rowCount.incrementAndGet();
                                    }
                                }
                                latch.countDown();
                            });

                    latch.await(10, java.util.concurrent.TimeUnit.SECONDS);

                    if (rowCount.get() == 0) {
                        PdfPCell empty = new PdfPCell(
                                new Phrase("No attendance records", bodyFont));
                        empty.setColspan(3);
                        empty.setPadding(6f);
                        empty.setHorizontalAlignment(Element.ALIGN_CENTER);
                        table.addCell(empty);
                    }

                    document.add(table);
                }

                document.close();

                // Always open the PDF immediately after saving
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                } else {
                    // No PDF viewer — let user pick any app to open it
                    Intent chooser = Intent.createChooser(intent, "Open PDF with...");
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(chooser);
                }
                showToast(context, "PDF saved to Downloads/Presently/");

            } catch (Exception e) {
                showToast(context, "PDF export failed: " + e.getMessage());
            }
        }).start();
    }

    private static void showToast(Context context, String msg) {
        new android.os.Handler(android.os.Looper.getMainLooper())
                .post(() -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show());
    }
}
