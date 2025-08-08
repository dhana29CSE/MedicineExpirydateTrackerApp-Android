package com.example.expirydatetracker;

import static com.example.expirydatetracker.NotificationHelper.showExpiryNotifications;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class MainActivity extends AppCompatActivity {

    EditText name, mfd, expiry, quantity, pack, mrp, company, id;
    Button add, update, delete, view, clear;
    DBHelper db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);
        createNotificationChannel();
        setDailyReminder();
        initializeViews();
        setButtonListeners();

        // Check expiry on app start
        showExpiryNotifications(this);
    }

    private void initializeViews() {
        id = findViewById(R.id.editId);
        name = findViewById(R.id.editName);
        mfd = findViewById(R.id.editMFD);
        expiry = findViewById(R.id.editEXP);
        quantity = findViewById(R.id.editQuantity);
        pack = findViewById(R.id.editPack);
        mrp = findViewById(R.id.editMRP);
        company = findViewById(R.id.editCompany);

        add = findViewById(R.id.btnadd);
        update = findViewById(R.id.btnupdate);
        delete = findViewById(R.id.btndelete);
        view = findViewById(R.id.btnview);
        clear = findViewById(R.id.btnClear);
        Button testNotify;
        testNotify = findViewById(R.id.btnTestNotification);

        testNotify.setOnClickListener(v -> {
            showExpiryNotifications(this);
        });

        clear.setOnClickListener(v -> {
            id.setText("");
            name.setText("");
            mfd.setText("");
            expiry.setText("");
            quantity.setText("");
            pack.setText("");
            mrp.setText("");
            company.setText("");
            Toast.makeText(this, "Fields cleared", Toast.LENGTH_SHORT).show();
        });

        mfd.setOnClickListener(v -> showDatePickerDialog(mfd));
        expiry.setOnClickListener(v -> showDatePickerDialog(expiry));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

    }

    private void setButtonListeners() {
        add.setOnClickListener(v -> {
            boolean inserted = db.insertMedicine(
                    name.getText().toString(),
                    mfd.getText().toString(),
                    expiry.getText().toString(),
                    Integer.parseInt(quantity.getText().toString()),
                    pack.getText().toString(),
                    Double.parseDouble(mrp.getText().toString()),
                    company.getText().toString()
            );
            Toast.makeText(this, inserted ? "Inserted" : "Failed", Toast.LENGTH_SHORT).show();
        });

        update.setOnClickListener(v -> {
            boolean updated = db.updateMedicine(
                    Integer.parseInt(id.getText().toString()),
                    name.getText().toString(),
                    mfd.getText().toString(),
                    expiry.getText().toString(),
                    Integer.parseInt(quantity.getText().toString()),
                    pack.getText().toString(),
                    Double.parseDouble(mrp.getText().toString()),
                    company.getText().toString()
            );
            Toast.makeText(this, updated ? "Updated" : "Failed", Toast.LENGTH_SHORT).show();
        });

        delete.setOnClickListener(v -> {
            boolean deleted = db.deleteMedicine(Integer.parseInt(id.getText().toString()));
            Toast.makeText(this, deleted ? "Deleted" : "Failed", Toast.LENGTH_SHORT).show();
        });

        view.setOnClickListener(v -> showAllMedicineData());
    }

    private void showDatePickerDialog(EditText editText) {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                    editText.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void showAllMedicineData() {
        Cursor cursor = db.getAllMedicines();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder buffer = new StringBuilder();
        while (cursor.moveToNext()) {
            buffer.append("ID: ").append(cursor.getInt(0)).append("\n");
            buffer.append("Name: ").append(cursor.getString(1)).append("\n");
            buffer.append("MFD: ").append(cursor.getString(2)).append("\n");
            buffer.append("Expiry: ").append(cursor.getString(3)).append("\n");
            buffer.append("Qty: ").append(cursor.getInt(4)).append("\n");
            buffer.append("Pack: ").append(cursor.getString(5)).append("\n");
            buffer.append("MRP: ").append(cursor.getDouble(6)).append("\n");
            buffer.append("Company: ").append(cursor.getString(7)).append("\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Medicine Details")
                .setMessage(buffer.toString())
                .setCancelable(true)
                .show();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "med_notify",
                    "Medicine Expiry",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void setDailyReminder() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_MUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 9);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }
}
