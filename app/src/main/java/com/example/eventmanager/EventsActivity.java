package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class EventsActivity extends AppCompatActivity {
    private Spinner spinnerAllEvents;
    private Button btnEditEvent;
    private TextView tvClosingDate;
    private EditText etSearch;
    private RecyclerView recyclerRegistrations;
    private FloatingActionButton fabAddEvent;
    private BottomNavigationView bottomNav;

    private DatabaseHelper dbHelper;
    private List<Event> allEvents;
    private RegistrationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        dbHelper = new DatabaseHelper(this);

        spinnerAllEvents = findViewById(R.id.spinnerAllEvents);
        btnEditEvent = findViewById(R.id.btnEditEvent);
        tvClosingDate = findViewById(R.id.tvClosingDate);
        etSearch = findViewById(R.id.etSearch);
        recyclerRegistrations = findViewById(R.id.recyclerRegistrations);
        fabAddEvent = findViewById(R.id.fab_add_event);
        bottomNav = findViewById(R.id.bottom_navigation);

        recyclerRegistrations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RegistrationAdapter(new ArrayList<>());
        recyclerRegistrations.setAdapter(adapter);

        bottomNav.setSelectedItemId(R.id.navigation_events);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_home) {
                startActivity(new Intent(EventsActivity.this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.navigation_settings) {
                startActivity(new Intent(EventsActivity.this, SettingsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return id == R.id.navigation_events;
        });

        fabAddEvent.setOnClickListener(v -> {
            startActivity(new Intent(EventsActivity.this, AddEditEventActivity.class));
        });

        btnEditEvent.setOnClickListener(v -> {
            int pos = spinnerAllEvents.getSelectedItemPosition();
            if (pos >= 0 && allEvents != null && !allEvents.isEmpty()) {
                Event event = allEvents.get(pos);
                Intent intent = new Intent(EventsActivity.this, AddEditEventActivity.class);
                intent.putExtra("event_id", event.getId());
                startActivity(intent);
            }
        });

        spinnerAllEvents.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Event event = allEvents.get(position);
                tvClosingDate.setText("Closing Date: " + event.getRegistrationClosingDate());
                loadRegistrations(event.getId(), etSearch.getText().toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                adapter.setRegistrations(new ArrayList<>());
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int pos = spinnerAllEvents.getSelectedItemPosition();
                if (pos >= 0 && allEvents != null && !allEvents.isEmpty()) {
                    loadRegistrations(allEvents.get(pos).getId(), s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.navigation_events);
        loadEvents();
    }

    private void loadEvents() {
        allEvents = dbHelper.getAllEvents();
        ArrayAdapter<Event> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, allEvents);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAllEvents.setAdapter(spinnerAdapter);

        if (!allEvents.isEmpty()) {
            Event event = allEvents.get(spinnerAllEvents.getSelectedItemPosition());
            loadRegistrations(event.getId(), etSearch.getText().toString());
            btnEditEvent.setEnabled(true);
        } else {
            tvClosingDate.setText("No events available");
            adapter.setRegistrations(new ArrayList<>());
            btnEditEvent.setEnabled(false);
        }
    }

    private void loadRegistrations(int eventId, String query) {
        List<Registration> regs = dbHelper.getRegistrationsForEvent(eventId, query);
        adapter.setRegistrations(regs);
    }
}
