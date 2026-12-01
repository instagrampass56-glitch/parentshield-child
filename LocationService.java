package com.parentshield.child.services;

import android.app.*;
import android.content.Intent;
import android.location.*;
import android.os.*;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.location.*;
import com.google.firebase.database.*;
import java.util.HashMap;

/** GPS location hर 1 min Firebase upload — silent foreground service */
public class LocationService extends Service {
    private FusedLocationProviderClient client;
    private LocationCallback callback;
    private DatabaseReference db;

    @Override public void onCreate() {
        super.onCreate();
        client = LocationServices.getFusedLocationProviderClient(this);
        db = FirebaseDatabase.getInstance().getReference("devices");
        startForeground(1, silentNotif("ps_loc"));
        startTracking();
    }

    private void startTracking() {
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 60000)
            .setMinUpdateDistanceMeters(10).build();
        callback = new LocationCallback() {
            @Override public void onLocationResult(LocationResult r) {
                Location loc = r.getLastLocation();
                if (loc != null) upload(loc);
            }
        };
        try { client.requestLocationUpdates(req, callback, Looper.getMainLooper()); }
        catch (SecurityException e) { stopSelf(); }
    }

    private void upload(Location loc) {
        String id = getSharedPreferences("ps",MODE_PRIVATE).getString("device_id","dev1");
        HashMap<String,Object> m = new HashMap<>();
        m.put("lat", loc.getLatitude()); m.put("lng", loc.getLongitude());
        m.put("accuracy", loc.getAccuracy()); m.put("speed", loc.getSpeed());
        m.put("timestamp", System.currentTimeMillis()); m.put("online", true);
        db.child(id).child("location").setValue(m);
        db.child(id).child("lastSeen").setValue(System.currentTimeMillis());
    }

    private Notification silentNotif(String channelId) {
        NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        NotificationChannel ch = new NotificationChannel(channelId,"",NotificationManager.IMPORTANCE_NONE);
        ch.setShowBadge(false); ch.setSound(null,null);
        nm.createNotificationChannel(ch);
        return new NotificationCompat.Builder(this,channelId)
            .setContentTitle("").setContentText("")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET).build();
    }

    @Override public int onStartCommand(Intent i, int f, int s) { return START_STICKY; }
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public void onDestroy() {
        if (callback != null) client.removeLocationUpdates(callback);
        startService(new Intent(this, AliveKeeperService.class));
    }
}