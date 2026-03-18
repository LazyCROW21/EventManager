package com.example.eventmanager;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExportUtil {
    public static void exportRegistrations(Context context, int eventId, DatabaseHelper dbHelper) {
        List<Registration> list = dbHelper.getRegistrationsForEvent(eventId, null);
        if (list.isEmpty()) {
            Toast.makeText(context, "No registrations to export", Toast.LENGTH_SHORT).show();
            return;
        }

        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadsDir, "event_" + eventId + "_registrations.csv");

        try (FileWriter writer = new FileWriter(file)) {
            writer.append("Name,Phone,Email,Age,Gender,Registration Date\n");
            for (Registration reg : list) {
                writer.append(escapeCsv(reg.getName())).append(",");
                writer.append(escapeCsv(reg.getPhone())).append(",");
                writer.append(escapeCsv(reg.getEmail())).append(",");
                writer.append(escapeCsv(reg.getAge())).append(",");
                writer.append(escapeCsv(reg.getGender())).append(",");
                writer.append(escapeCsv(reg.getRegistrationDate())).append("\n");
            }
            Toast.makeText(context, "Exported to Downloads: " + file.getName(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show();
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",")) {
            return "\"" + value + "\"";
        }
        return value;
    }
}
