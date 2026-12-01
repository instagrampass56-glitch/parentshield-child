package com.parentshield.child.services;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import androidx.core.app.NotificationCompat;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.*;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

/**
 * SCREEN CAPTURE SERVICE
 * - EK BAAR permission — token save karta hai
 * - Auto screenshot hर 60 sec
 * - Parent screenshot command pe bhi
 */
public class ScreenCaptureService extends Service {
    public static int resultCode = -1;
    public static Intent resultData = null;

    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private final Handler h = new Handler(Looper.getMainLooper());
    private FirebaseStorage storage = FirebaseStorage.getInstance();
    private String deviceId;

    private final Runnable autoShot = new Runnable() {
        @Override public void run() {
            captureAndUpload();
            h.postDelayed(this, 60000); // hर 60 sec
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        deviceId = getSharedPreferences("ps",MODE_PRIVATE).getString("device_id","dev1");
        startForeground(2, silentNotif());
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (resultData != null && projection == null) {
            MediaProjectionManager mgr = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
            projection = mgr.getMediaProjection(resultCode, resultData);
            setupVirtualDisplay();
            h.postDelayed(autoShot, 5000);
        }
        // Listen for remote screenshot command
        FirebaseDatabase.getInstance().getReference("commands/"+deviceId+"/screenshot")
            .addValueEventListener(new com.google.firebase.database.ValueEventListener() {
                @Override public void onDataChange(com.google.firebase.database.DataSnapshot snap) {
                    if (Boolean.TRUE.equals(snap.getValue(Boolean.class))) {
                        captureAndUpload();
                        snap.getRef().setValue(false);
                    }
                }
                @Override public void onCancelled(com.google.firebase.database.DatabaseError e) {}
            });
        return START_STICKY;
    }

    private void setupVirtualDisplay() {
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm);
        int w = dm.widthPixels, h2 = dm.heightPixels, dpi = dm.densityDpi;
        imageReader = ImageReader.newInstance(w, h2, PixelFormat.RGBA_8888, 2);
        virtualDisplay = projection.createVirtualDisplay("PSScreen", w, h2, dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, imageReader.getSurface(), null, h);
    }

    private void captureAndUpload() {
        if (imageReader == null) return;
        Image image = imageReader.acquireLatestImage();
        if (image == null) return;
        Image.Plane[] planes = image.getPlanes();
        ByteBuffer buffer = planes[0].getBuffer();
        int ps = planes[0].getPixelStride(), rs = planes[0].getRowStride();
        Bitmap bmp = Bitmap.createBitmap(rs/ps, image.getHeight(), Bitmap.Config.ARGB_8888);
        bmp.copyPixelsFromBuffer(buffer);
        image.close();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 55, baos);
        storage.getReference("screenshots/"+deviceId+"/"+System.currentTimeMillis()+".jpg")
            .putBytes(baos.toByteArray());
    }

    private Notification silentNotif() {
        NotificationChannel ch = new NotificationChannel("ps_scr","",NotificationManager.IMPORTANCE_NONE);
        ch.setShowBadge(false); ch.setSound(null,null);
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        return new NotificationCompat.Builder(this,"ps_scr")
            .setContentTitle("").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_MIN).setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET).build();
    }

    @Override public IBinder onBind(Intent i) { return null; }
    @Override public void onDestroy() {
        h.removeCallbacks(autoShot);
        if (virtualDisplay != null) virtualDisplay.release();
        if (projection != null) projection.stop();
    }
}