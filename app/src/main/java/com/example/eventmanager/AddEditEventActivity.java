package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditEventActivity extends AppCompatActivity {
    private TextView tvHeader;
    private EditText etTitle, etDescription, etPoster, etEventDate, etClosingDate, etMaxSeats;
    private Button btnSave;

    private DatabaseHelper dbHelper;
    private int eventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_event);

        dbHelper = new DatabaseHelper(this);

        tvHeader = findViewById(R.id.tvHeader);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPoster = findViewById(R.id.etPoster);
        etEventDate = findViewById(R.id.etEventDate);
        etClosingDate = findViewById(R.id.etClosingDate);
        etMaxSeats = findViewById(R.id.etMaxSeats);
        btnSave = findViewById(R.id.btnSave);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("event_id")) {
            eventId = intent.getIntExtra("event_id", -1);
            if (eventId != -1) {
                tvHeader.setText("Edit Event");
                loadEventData(eventId);
            }
        }

        btnSave.setOnClickListener(v -> saveEvent());
    }

    private void loadEventData(int id) {
        Event event = dbHelper.getEvent(id);
        if (event != null) {
            etTitle.setText(event.getTitle());
            etDescription.setText(event.getDescription());
            etPoster.setText(event.getPoster());
            etEventDate.setText(event.getEventDate());
            etClosingDate.setText(event.getRegistrationClosingDate());
            etMaxSeats.setText(String.valueOf(event.getMaxSeats()));
        }
    }

    private void saveEvent() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String poster = etPoster.getText().toString().trim();
        String eventDate = etEventDate.getText().toString().trim();
        String closingDate = etClosingDate.getText().toString().trim();
        String maxSeatsStr = etMaxSeats.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
            return;
        }

        int maxSeats = 0;
        if (!maxSeatsStr.isEmpty()) {
            try {
                maxSeats = Integer.parseInt(maxSeatsStr);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        Event event = new Event(eventId == -1 ? 0 : eventId, title, desc, poster, eventDate, closingDate, maxSeats);

        if (eventId == -1) {
            long result = dbHelper.addEvent(event);
            if (result > 0) {
                Toast.makeText(this, "Event Added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error adding event", Toast.LENGTH_SHORT).show();
            }
        } else {
            int result = dbHelper.updateEvent(event);
            if (result > 0) {
                Toast.makeText(this, "Event Updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating event", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
