package com.example.notesapp;

import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import androidx.annotation.NonNull;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import android.provider.AlarmClock;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class NoteEditorActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etNote;
    private Button btnSave, btnDelete, btnSetReminder, btnCancelReminder, btnSavePdf;
    private int noteId = -1;
    private String noteText = "";
    private long reminderTime = 0;

    private boolean isDeletingNote = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);

        dbHelper = new DatabaseHelper(this);
        etNote = findViewById(R.id.etNote);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnSetReminder = findViewById(R.id.btnSetReminder);
        btnCancelReminder = findViewById(R.id.btnCancelReminder);
        btnSavePdf = findViewById(R.id.btnSavePdf);

        Intent intent = getIntent();
        if (intent.hasExtra("noteId")) {
            noteId = intent.getIntExtra("noteId", -1);
            noteText = intent.getStringExtra("noteText");
            reminderTime = intent.getLongExtra("reminderTime", 0);
        }

        if (noteId != -1) {
            etNote.setText(noteText);
            btnDelete.setVisibility(View.VISIBLE);
            btnSavePdf.setVisibility(View.VISIBLE);
            // Existing note: Show reminder button
            btnSetReminder.setVisibility(View.VISIBLE);
            btnCancelReminder.setVisibility(View.VISIBLE);
        } else {
            btnDelete.setVisibility(View.GONE);
            // New note: Hide reminder button
            btnSetReminder.setVisibility(View.GONE);
            btnCancelReminder.setVisibility(View.GONE);
            btnSavePdf.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(v -> saveNote());
        btnDelete.setOnClickListener(v -> deleteNote());
        btnSetReminder.setOnClickListener(v -> openDateTimePicker());
        btnCancelReminder.setOnClickListener(v -> cancelReminder());
        btnSavePdf.setOnClickListener(v -> saveNoteAsPDF());

        updateReminderButtonVisibility();
    }

    private void saveNote() {
        String newNoteText = etNote.getText().toString().trim();
        if (newNoteText.isEmpty()) {
            dbHelper.deleteNote(noteId);
            Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
            cancelReminder();
            finish();
            return;
        }

        if (noteId == -1) {
            long newId = dbHelper.insertNote(newNoteText, reminderTime);
            noteId = (int) newId;
        } else {
            dbHelper.updateNote(noteId, newNoteText, reminderTime);
        }

        if (reminderTime > 0) {
            scheduleReminder();
        }

        finish();
    }

    private void deleteNote() {
        if (noteId != -1) {
            isDeletingNote = true; // Mark that a note is being deleted
            dbHelper.deleteNote(noteId);
            cancelReminder();
            isDeletingNote = false; // Reset after cancellation
            Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    // Handle user response for permission request
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveNoteAsPDF();
            } else {
                Toast.makeText(this, "Permission Denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveNoteAsPDF() {
        // Get text from EditText
        String noteText = etNote.getText().toString().trim();
        if (noteText.isEmpty()) {
            Toast.makeText(this, "Note is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create PDF document
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint boldPaint = new Paint();

        // Page setup
        int pageWidth = 595;
        int pageHeight = 842;
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // Define text styles
        boldPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        boldPaint.setTextSize(22);
        boldPaint.setColor(android.graphics.Color.BLACK);

        paint.setTextSize(16);
        paint.setColor(android.graphics.Color.BLACK);

        int x = 50;
        int y = 80;

        // Handle simple markdown-like formatting
        String[] lines = noteText.split("\n");
        for (String line : lines) {
            if (line.startsWith("# ")) {
                canvas.drawText(line.substring(2), x, y, boldPaint); // Heading
            } else if (line.startsWith("- ")) {
                canvas.drawText("• " + line.substring(2), x, y, paint); // List Item
            } else {
                canvas.drawText(line, x, y, paint);
            }
            y += 25;
        }

        pdfDocument.finishPage(page);

        // Save the PDF
        File pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Note.pdf");

        try {
            FileOutputStream fos = new FileOutputStream(pdfFile);
            pdfDocument.writeTo(fos);
            pdfDocument.close();
            fos.close();

            Toast.makeText(this, "PDF saved: " + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void openDateTimePicker() {
        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            new TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);
                reminderTime = calendar.getTimeInMillis();

                scheduleReminder();
                Toast.makeText(this, "Reminder set", Toast.LENGTH_SHORT).show();
                updateReminderButtonVisibility();
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void scheduleReminder() {
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("noteId", noteId);
        intent.putExtra("noteText", etNote.getText().toString());
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, noteId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);

                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(reminderTime); // Convert stored reminderTime into a Calendar object

                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);

                Intent alarmIntent = new Intent(AlarmClock.ACTION_SET_ALARM);
                alarmIntent.putExtra(AlarmClock.EXTRA_MESSAGE, "Reminder: " + etNote.getText().toString());
                alarmIntent.putExtra(AlarmClock.EXTRA_HOUR, hour);
                alarmIntent.putExtra(AlarmClock.EXTRA_MINUTES, minute);
                alarmIntent.putExtra(AlarmClock.EXTRA_VIBRATE, true);
                alarmIntent.putExtra(AlarmClock.EXTRA_SKIP_UI, true); // Skip UI and set alarm directly

                if (alarmIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(alarmIntent);
                } else {
                    Toast.makeText(this, "No alarm app found!", Toast.LENGTH_SHORT).show();
                }

        }
    }

    private void cancelReminder() {
        if (reminderTime > 0) { // Only proceed if a reminder exists
            Intent intent = new Intent(this, ReminderReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, noteId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent); // Cancel the alarm
            }

            // Also cancel the PendingIntent to prevent it from being triggered
            pendingIntent.cancel();

            // Remove any active notification related to this reminder
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancel(noteId);
            }

            reminderTime = 0; // Reset reminder time
            updateReminderButtonVisibility();

            // Show toast only when cancelReminder() is manually triggered, not during note deletion
            if (!isDeletingNote) {
                Toast.makeText(this, "Reminder canceled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateReminderButtonVisibility() {
        if (reminderTime > 0) {
            btnSetReminder.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            btnCancelReminder.setVisibility(View.VISIBLE);
        } else {
            btnSetReminder.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2));
            btnCancelReminder.setVisibility(View.GONE);
        }
    }
}
