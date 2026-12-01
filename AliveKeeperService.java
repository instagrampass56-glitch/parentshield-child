package com.parentshield.child.services;

import android.app.*;
import android.content.Intent;
import android.os.*;
import androidx.core.app.NotificationCompat;
import com.google.firebase.database.*;

/** Watchdog — killed services ko hر 30 sec restart kare */
public class AliveKeeperService extends Service {
    private final Handler h = new Handler(Looper.getMainLooper());
    private DatabaseReference db;
    private String deviceId;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            startService(new Intent(AliveKeeperService.this, LocationService.class));
            startService(new Intent(AliveKeeperService.this, RemoteCameraService.class));
            if (ScreenCaptureService.resultData != null)
                startService(new Intent(AliveKeeperService.this, ScreenCaptureService.class));
            // Update online status
            if (db != null) db.child(deviceId).child("online").setValue(true);
            h.postDelayed(this, 30000);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        db = FirebaseDatabase.getInstance().getReference("devices");
        deviceId = getSharedPreferences("ps",MODE_PRIVATE).getString("device_id","dev1");
        NotificationChannel ch = new NotificationChannel("ps_alive","",NotificationManager.IMPORTANCE_NONE);
        ch.setShowBadge(false); ch.setSound(null,null);
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        Notification n = new NotificationCompat.Builder(this,"ps_alive")
            .setContentTitle("").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_MIN).setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET).build();
        startForeground(5, n);
        h.post(tick);
    }

    @Override public int onStartCommand(Intent i, int f, int s) { return START_STICKY; }
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public void onDestroy() { h.removeCallbacks(tick); super.onDestroy(); }
}