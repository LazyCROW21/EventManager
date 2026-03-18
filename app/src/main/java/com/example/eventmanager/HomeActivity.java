package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private Spinner spinnerEvents;
    private EditText etName, etPhone, etEmail, etAge, etGender;
    private Button btnSubmit;
    private FloatingActionButton fabEvents;
    private BottomNavigationView bottomNav;
    
    private DatabaseHelper dbHelper;
    private List<Event> validEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);

        spinnerEvents = findViewById(R.id.spinnerEvents);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etAge = findViewById(R.id.etAge);
        etGender = findViewById(R.id.etGender);
        btnSubmit = findViewById(R.id.btnSubmit);
        fabEvents = findViewById(R.id.fab_events);
        bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setSelectedItemId(R.id.navigation_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_events) {
                startActivity(new Intent(HomeActivity.this, EventsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.navigation_settings) {
                startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return id == R.id.navigation_home;
        });

        fabEvents.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, EventsActivity.class));
        });

        btnSubmit.setOnClickListener(v -> submitRegistration());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadValidEvents();
        bottomNav.setSelectedItemId(R.id.navigation_home);
    }

    private void loadValidEvents() {
        validEvents = dbHelper.getValidEventsForRegistration();
        ArrayAdapter<Event> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, validEvents);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEvents.setAdapter(adapter);
    }

    private void submitRegistration() {
        if (validEvents == null || validEvents.isEmpty()) {
            Toast.makeText(this, "No valid events available", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPos = spinnerEvents.getSelectedItemPosition();
        if (selectedPos < 0) {
            Toast.makeText(this, "Please select an event", Toast.LENGTH_SHORT).show();
            return;
        }

        Event selectedEvent = validEvents.get(selectedPos);
        
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String gender = etGender.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Name and Phone are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Registration reg = new Registration();
        reg.setEventId(selectedEvent.getId());
        reg.setName(name);
        reg.setPhone(phone);
        reg.setEmail(email);
        reg.setAge(age);
        reg.setGender(gender);

        long id = dbHelper.addRegistration(reg);
        if (id > 0) {
            Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
            clearForm();
        } else {
            Toast.makeText(this, "Failed to register", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        etName.setText("");
        etPhone.setText("");
        etEmail.setText("");
        etAge.setText("");
        etGender.setText("");
        if (spinnerEvents.getAdapter() != null && spinnerEvents.getAdapter().getCount() > 0) {
            spinnerEvents.setSelection(0);
        }
    }
}
