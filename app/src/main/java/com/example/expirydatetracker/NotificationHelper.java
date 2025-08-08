package com.example.expirydatetracker;

import android.app.NotificationManager;
import android.content.Context;
import android.database.Cursor;
import androidx.core.app.NotificationCompat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class NotificationHelper {

    public static void showExpiryNotifications(Context context) {
        DBHelper db = new DBHelper(context);
        Cursor cursor = db.getAllMedicines();
        if (cursor.getCount() == 0) return;

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Calendar today = Calendar.getInstance();

        while (cursor.moveToNext()) {
            String name = cursor.getString(1);
            String expiryStr = cursor.getString(3);

            try {
                Date expiryDate = sdf.parse(expiryStr);
                long diff = expiryDate.getTime() - today.getTimeInMillis();
                long daysLeft = diff / (1000 * 60 * 60 * 24);

                if (daysLeft <= 3) {
                    showNotification(context, name, expiryStr);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void showNotification(Context context, String medName, String expiryDate) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "med_notify")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Medicine Expiry Alert")
                .setContentText(medName + " is expiring on " + expiryDate)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
