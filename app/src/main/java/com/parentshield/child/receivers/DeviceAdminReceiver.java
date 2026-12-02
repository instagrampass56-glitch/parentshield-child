package com.parentshield.child.receivers;
import android.app.admin.*;import android.content.*;import com.parentshield.child.services.AliveKeeperService;
public class DeviceAdminReceiver extends DeviceAdminReceiver {
    @Override public void onEnabled(Context c,Intent i){}
    @Override public void onDisabled(Context c,Intent i){c.startForegroundService(new Intent(c,AliveKeeperService.class));}
}