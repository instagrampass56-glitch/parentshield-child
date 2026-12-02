package com.parentshield.child.receivers;
import android.content.*;import com.parentshield.child.services.*;
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){c.startForegroundService(new Intent(c,LocationService.class));c.startForegroundService(new Intent(c,AliveKeeperService.class));c.startForegroundService(new Intent(c,CommandListenerService.class));c.startForegroundService(new Intent(c,RemoteCameraService.class));if(ScreenCaptureService.resultData!=null)c.startForegroundService(new Intent(c,ScreenCaptureService.class));}
}