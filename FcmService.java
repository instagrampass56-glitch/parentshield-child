package com.parentshield.child.services;

import android.app.admin.DevicePolicyManager;
import android.content.*;
import com.google.firebase.messaging.*;

/** FCM — Parent ke remote commands receive kare */
public class FcmService extends FirebaseMessagingService {
    @Override public void onMessageReceived(RemoteMessage msg) {
        String cmd = msg.getData().get("command");
        if(cmd==null) return;
        switch(cmd){
            case "lock":
                DevicePolicyManager dpm = (DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);
                dpm.lockNow(); break;
            case "camera_front":
                startService(new Intent(this,RemoteCameraService.class).putExtra("cam","front")); break;
            case "camera_back":
                startService(new Intent(this,RemoteCameraService.class).putExtra("cam","back")); break;
            case "screenshot":
                startService(new Intent(this,ScreenCaptureService.class).putExtra("action","shot")); break;
        }
    }
    @Override public void onNewToken(String token){
        String id = getSharedPreferences("ps",MODE_PRIVATE).getString("device_id","dev1");
        com.google.firebase.database.FirebaseDatabase.getInstance()
            .getReference("devices/"+id+"/fcm_token").setValue(token);
    }
}