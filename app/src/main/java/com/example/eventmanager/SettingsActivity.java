package com.example.eventmanager;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private EditText etNewUsername, etNewPassword;
    private Button btnUpdateCredentials, btnExport, btnLogout;
    private Spinner spinnerExportEvent;
    private BottomNavigationView bottomNav;

    private DatabaseHelper dbHelper;
    private List<Event> allEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dbHelper = new DatabaseHelper(this);

        etNewUsername = findViewById(R.id.etNewUsername);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnUpdateCredentials = findViewById(R.id.btnUpdateCredentials);
        spinnerExportEvent = findViewById(R.id.spinnerExportEvent);
        btnExport = findViewById(R.id.btnExport);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setSelectedItemId(R.id.navigation_settings);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_home) {
                startActivity(new Intent(SettingsActivity.this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.navigation_events) {
                startActivity(new Intent(SettingsActivity.this, EventsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return id == R.id.navigation_settings;
        });

        btnUpdateCredentials.setOnClickListener(v -> {
            String u = etNewUsername.getText().toString().trim();
            String p = etNewPassword.getText().toString().trim();
            if (!u.isEmpty() && !p.isEmpty()) {
                SharedPreferences prefs = getSharedPreferences("EventAppPrefs", MODE_PRIVATE);
                prefs.edit().putString("username", u).putString("password", p).apply();
                Toast.makeText(this, "Credentials updated", Toast.LENGTH_SHORT).show();
                etNewUsername.setText("");
                etNewPassword.setText("");
            } else {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        btnExport.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 100);
                    return;
                }
            }
            performExport();
        });

        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("EventAppPrefs", MODE_PRIVATE);
            prefs.edit().putBoolean("isLoggedIn", false).apply();
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void performExport() {
        int pos = spinnerExportEvent.getSelectedItemPosition();
        if (pos >= 0 && allEvents != null && !allEvents.isEmpty()) {
            Event event = allEvents.get(pos);
            CsvExportUtil.exportRegistrations(this, event.getId(), dbHelper);
        } else {
            Toast.makeText(this, "No event selected", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            performExport();
        } else {
            Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.navigation_settings);
        loadEvents();
    }

    private void loadEvents() {
        allEvents = dbHelper.getAllEvents();
        ArrayAdapter<Event> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, allEvents);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExportEvent.setAdapter(spinnerAdapter);
        if (allEvents.isEmpty()) {
            btnExport.setEnabled(false);
        } else {
            btnExport.setEnabled(true);
        }
    }
}
