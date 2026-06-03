package com.sams.attendance.utils;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import com.sams.attendance.models.AttendanceRecord;
import com.sams.attendance.models.AttendanceSummary;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportHelper {

    public interface ExportCallback {
        void onSuccess(File file);
        void onError(String error);
    }

    public static void exportToPDF(Context context, List<AttendanceSummary> summaries,
                                    String title, ExportCallback callback) {
        new Thread(() -> {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);

            android.graphics.Canvas canvas = page.getCanvas();
            Paint paint = new Paint();

            // Title
            paint.setTextSize(24f);
            paint.setFakeBoldText(true);
            canvas.drawText("SAMS - " + title, 40, 60, paint);

            // Date
            paint.setTextSize(12f);
            paint.setFakeBoldText(false);
            String date = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date());
            canvas.drawText("Generated: " + date, 40, 85, paint);

            // Line
            paint.setStrokeWidth(1f);
            canvas.drawLine(40, 95, 555, 95, paint);

            // Table Header
            paint.setTextSize(11f);
            paint.setFakeBoldText(true);
            canvas.drawText("Student Name", 40, 120, paint);
            canvas.drawText("Class", 200, 120, paint);
            canvas.drawText("Present", 300, 120, paint);
            canvas.drawText("Total", 370, 120, paint);
            canvas.drawText("%", 430, 120, paint);
            canvas.drawText("Status", 480, 120, paint);

            canvas.drawLine(40, 128, 555, 128, paint);

            // Table Data
            paint.setFakeBoldText(false);
            int y = 148;
            for (AttendanceSummary s : summaries) {
                if (y > 800) {
                    document.finishPage(page);
                    pageInfo = new PdfDocument.PageInfo.Builder(595, 842, document.getPages().size() + 1).create();
                    page = document.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 40;
                }
                canvas.drawText(s.getStudentName() != null ? s.getStudentName() : "", 40, y, paint);
                canvas.drawText(s.getClassName() != null ? s.getClassName() : "", 200, y, paint);
                canvas.drawText(String.valueOf(s.getPresentCount()), 300, y, paint);
                canvas.drawText(String.valueOf(s.getTotalClasses()), 370, y, paint);
                canvas.drawText(String.format("%.1f%%", s.getPercentage()), 430, y, paint);
                canvas.drawText(s.getAttendanceStatus(), 480, y, paint);
                y += 25;
            }

            document.finishPage(page);

            try {
                File dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "SAMS");
                if (!dir.exists()) dir.mkdirs();

                String fileName = "SAMS_Report_" + System.currentTimeMillis() + ".pdf";
                File file = new File(dir, fileName);
                FileOutputStream fos = new FileOutputStream(file);
                document.writeTo(fos);
                fos.close();
                document.close();

                // Run on main thread
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                        callback.onSuccess(file));

            } catch (IOException e) {
                document.close();
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                        callback.onError(e.getMessage()));
            }
        }).start();
    }
}
