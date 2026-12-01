package com.parentshield.child.receivers;

import android.content.*;
import com.parentshield.child.services.*;

/** BOOT pe automatically sab services start */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        ctx.startForegroundService(new Intent(ctx, LocationService.class));
        ctx.startForegroundService(new Intent(ctx, AliveKeeperService.class));
        ctx.startForegroundService(new Intent(ctx, RemoteCameraService.class));
        if(ScreenCaptureService.resultData!=null)
            ctx.startForegroundService(new Intent(ctx, ScreenCaptureService.class));
    }
}