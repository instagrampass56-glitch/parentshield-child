package com.parentshield.child.services;

import android.app.*;
import android.content.Intent;
import android.graphics.ImageFormat;
import android.hardware.camera2.*;
import android.media.ImageReader;
import android.os.*;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import com.google.firebase.database.*;
import com.google.firebase.storage.*;
import java.nio.ByteBuffer;
import java.util.Collections;

/** Remote camera — Firebase command pe front/back photo leta hai */
public class RemoteCameraService extends Service {
    private CameraManager camMgr;
    private FirebaseStorage storage = FirebaseStorage.getInstance();
    private DatabaseReference cmdRef;
    private String deviceId;

    @Override public void onCreate() {
        super.onCreate();
        camMgr = (CameraManager) getSystemService(CAMERA_SERVICE);
        deviceId = getSharedPreferences("ps",MODE_PRIVATE).getString("device_id","dev1");
        startForeground(3, silentNotif());
        listenCommands();
    }

    private void listenCommands() {
        cmdRef = FirebaseDatabase.getInstance().getReference("commands/"+deviceId);
        cmdRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                if (snap.hasChild("camera_front") && Boolean.TRUE.equals(snap.child("camera_front").getValue(Boolean.class))) {
                    capturePhoto("1"); cmdRef.child("camera_front").setValue(false);
                }
                if (snap.hasChild("camera_back") && Boolean.TRUE.equals(snap.child("camera_back").getValue(Boolean.class))) {
                    capturePhoto("0"); cmdRef.child("camera_back").setValue(false);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void capturePhoto(String camId) {
        try {
            ImageReader reader = ImageReader.newInstance(1280,720,ImageFormat.JPEG,1);
            camMgr.openCamera(camId, new CameraDevice.StateCallback() {
                @Override public void onOpened(@NonNull CameraDevice cam) {
                    try {
                        cam.createCaptureSession(Collections.singletonList(reader.getSurface()),
                            new CameraCaptureSession.StateCallback() {
                                @Override public void onConfigured(@NonNull CameraCaptureSession sess) {
                                    try {
                                        CaptureRequest.Builder b = cam.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                                        b.addTarget(reader.getSurface());
                                        sess.capture(b.build(), new CameraCaptureSession.CaptureCallback(){
                                            @Override public void onCaptureCompleted(@NonNull CameraCaptureSession s,@NonNull CaptureRequest r,@NonNull android.hardware.camera2.TotalCaptureResult res){
                                                android.media.Image img = reader.acquireLatestImage();
                                                if(img!=null){
                                                    ByteBuffer buf = img.getPlanes()[0].getBuffer();
                                                    byte[] data = new byte[buf.remaining()]; buf.get(data);
                                                    img.close(); cam.close();
                                                    String side = camId.equals("1")?"front":"back";
                                                    storage.getReference("camera/"+deviceId+"/"+side+"_"+System.currentTimeMillis()+".jpg").putBytes(data);
                                                }
                                            }
                                        }, null);
                                    } catch(Exception e){ cam.close(); }
                                }
                                @Override public void onConfigureFailed(@NonNull CameraCaptureSession s){cam.close();}
                            }, null);
                    } catch(Exception e){ cam.close(); }
                }
                @Override public void onDisconnected(@NonNull CameraDevice c){c.close();}
                @Override public void onError(@NonNull CameraDevice c,int e){c.close();}
            }, new Handler(Looper.getMainLooper()));
        } catch(Exception e){ e.printStackTrace(); }
    }

    private Notification silentNotif() {
        NotificationChannel ch = new NotificationChannel("ps_cam","",NotificationManager.IMPORTANCE_NONE);
        ch.setShowBadge(false); ch.setSound(null,null);
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        return new NotificationCompat.Builder(this,"ps_cam")
            .setContentTitle("").setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_MIN).setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET).build();
    }

    @Override public int onStartCommand(Intent i,int f,int s){return START_STICKY;}
    @Override public IBinder onBind(Intent i){return null;}
}